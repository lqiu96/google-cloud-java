#!/bin/bash
# Copyright 2019 Google LLC
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

set -eo pipefail

## Get the directory of the build script
scriptDir=$(realpath $(dirname "${BASH_SOURCE[0]}"))
## cd to the parent directory, i.e. the root of the git repo
cd ${scriptDir}/..

# include common functions
source ${scriptDir}/common.sh

# Use GCP Maven Mirror (with Maven Central fallback)
setup_maven_mirror

setup_application_credentials

if [ -f "${KOKORO_GFILE_DIR}/secret_manager/java-bigqueryconnection-samples-secrets" ]; then
  source "${KOKORO_GFILE_DIR}/secret_manager/java-bigqueryconnection-samples-secrets"
fi

# Ensure post-build coverage reporting, log coercion, flakybot reporting, and
# setup_cloud() teardown always run on both passing and failing builds (relying
# on set -e for fail-fast behavior), while preserving the exact exit code.
SETUP_CLOUD_DEFER_TRAP="true"
SETUP_CLOUD_DESTROY_REGISTERED="false"
function finalize_build() {
  local exit_code=$?

  # Prevent a post-build reporting/teardown error from skipping subsequent
  # steps or masking exit_code.
  set +e

  cd "${scriptDir}/.." || true

  if [[ "${exit_code}" -eq 0 && "${REPORT_COVERAGE}" == "true" ]]; then
    bash "${KOKORO_GFILE_DIR}/codecov.sh"
    exit_code=$?
  fi

  # fix output location of logs (Kokoro/Sponge only)
  if [[ -n "${KOKORO_JOB_NAME:-}" ]]; then
    bash .kokoro/coerce_logs.sh || echo "Warning: coerce_logs.sh failed with exit code $?" >&2
  fi

  if [[ "${ENABLE_FLAKYBOT}" == "true" ]]; then
    chmod +x "${KOKORO_GFILE_DIR}/linux_amd64/flakybot" &&
      "${KOKORO_GFILE_DIR}/linux_amd64/flakybot" -repo=googleapis/google-cloud-java ||
      echo "Warning: flakybot failed with exit code $?" >&2
  fi

  if [[ "${CLEANUP_TARGET_DIRS}" == "true" ]]; then
    cleanup_non_report_targets "${scriptDir:?}/.." ||
      echo "Warning: cleanup_non_report_targets failed with exit code $?" >&2
  fi

  if [[ "${SETUP_CLOUD_DESTROY_REGISTERED}" == "true" ]]; then
    # Run in a subshell outside || so bash does not suppress set -e inside
    # .cloud/helpers/destroy.sh, and so destroy.sh's set -eo pipefail or
    # explicit exit calls cannot leak into finalize_build.
    local destroy_exit=0
    ( set -eo pipefail; destroy_cloud )
    destroy_exit=$?
    if [[ "${destroy_exit}" -ne 0 ]]; then
      echo "Warning: destroy_cloud failed with exit code ${destroy_exit}" >&2
      if [[ "${exit_code}" -eq 0 ]]; then
        exit_code="${destroy_exit}"
      fi
    fi
  fi

  echo "exiting with ${exit_code}"
  exit "${exit_code}"
}
trap finalize_build EXIT

case ${JOB_TYPE} in
  test)
    MAVEN_GOAL="test"
    if [[ -n "${BUILD_SUBDIR}" ]]
    then
      # Targeted module build (invoked by split-units for handwritten/combo libraries).
      # Compiles and runs all unit tests for the specific changed library submodule.
      echo "Compiling and building all modules for ${BUILD_SUBDIR}"
      install_modules "${BUILD_SUBDIR}"
      echo "Running in subdir: ${BUILD_SUBDIR}"
      pushd "${BUILD_SUBDIR}"
      EXCLUDE_PROJECTS_OPTS=()
    else
      # Full monorepo smoke pass across Java runtime matrix versions (units job).
      # Pure GAPIC-generated modules skip unit tests by default via <skipUnitTests>true</skipUnitTests>
      # in google-cloud-jar-parent; generator correctness and GAX runtime behaviors are covered by
      # java-showcase (showcase.yaml). Running a parallel compile pass confirms compatibility
      # across all supported JDKs in ~2 minutes instead of 40+ minutes.
      MAVEN_GOAL="compile"
      # gapic-generator-java is a code generation tool tested in its own dedicated workflow
      # (sdk-platform-java-ci.yaml). Excluding it from bulk unit test runs saves 2-3 minutes per
      # Java runtime matrix job and avoids reactor dependency resolution race conditions.
      EXCLUDE_PROJECTS_OPTS=("--projects" "!sdk-platform-java/gapic-generator-java,!sdk-platform-java/gapic-generator-java-pom-parent")
      install_modules "sdk-platform-java"
    fi
    echo "MAVEN_GOAL: ${MAVEN_GOAL}"
    echo "SUREFIRE_JVM_OPT: ${SUREFIRE_JVM_OPT:-}"
    retry_with_backoff 3 10 \
      mvn ${MAVEN_GOAL} \
        -B -ntp \
        -Pquick-build \
        -Dorg.slf4j.simpleLogger.showDateTime=true \
        -Dorg.slf4j.simpleLogger.dateTimeFormat=HH:mm:ss:SSS \
        -Dmaven.wagon.http.retryHandler.count=5 \
        "${EXCLUDE_PROJECTS_OPTS[@]}" \
        ${SUREFIRE_JVM_OPT:-} \
        -T 1C

    if [[ -n "${BUILD_SUBDIR}" ]]
    then
      echo "restoring directory"
      popd
    fi
    echo "Finished running unit tests"
    ;;
  install)
    if [[ -n "${BUILD_SUBDIR}" ]]
    then
      echo "Compiling and building all modules for ${BUILD_SUBDIR}"
      install_modules "${BUILD_SUBDIR}"
    else
      install_modules "sdk-platform-java"
      retry_with_backoff 3 10 \
        mvn install \
          -B -ntp \
          -Pquick-build \
          -P=-clirr-compatibility-check \
          -Dorg.slf4j.simpleLogger.showDateTime=true \
          -Dorg.slf4j.simpleLogger.dateTimeFormat=HH:mm:ss:SSS \
          -Dmaven.wagon.http.retryHandler.count=5 \
          -DskipTests=true \
          --also-make \
          -T 1C
    fi
    ;;
  integration)
    generate_modified_modules_list
    if [[ "$(release_please_snapshot_pull_request)" == "true" ]]; then
      echo "Skipping integration tests as this is Release Please SNAPSHOT pull request."
    elif [[ ${#modified_module_list[@]} -gt 0 ]]; then
      filter_modules_with_integration_tests
      if [[ ${#filtered_it_module_list[@]} -eq 0 ]]; then
        echo "No modified modules contain integration tests. Skipping."
      else
        module_list=$(
          IFS=,
          echo "${filtered_it_module_list[*]}"
        )
        setup_cloud "$module_list"
        install_modules "$module_list"
        run_integration_tests "$module_list"
      fi
    else
      echo "No Integration Tests to run"
    fi
    ;;
  integration-single)
    if [[ "$(release_please_snapshot_pull_request)" == "true" ]]; then
      echo "Not running integration checks -- this is Release Please SNAPSHOT pull request."
    # Run tests if:
    # 1. Global overrides require testing all modules (e.g. parent POM, sdk-platform-java, auth)
    # 2. This specific module was modified
    # 3. An upstream dependency of this module was modified (e.g. java-spanner or grpc-gcp-java for java-spanner-jdbc)
    elif ! should_test_all_modules && ! is_module_modified "${BUILD_SUBDIR}" && ! is_upstream_module_modified "${BUILD_SUBDIR}"; then
      echo "${BUILD_SUBDIR} not modified and no upstream dependencies modified, skipping split integration test"
    else
      echo "${BUILD_SUBDIR} (or an upstream dependency) modified, running split integration test"
      if [[ "${FAST_IT_BUILD}" == "true" ]]; then
        echo "Installing upstream dependencies for ${BUILD_SUBDIR}"
        install_upstream_deps "${BUILD_SUBDIR}"
      else
        echo "Compiling and building all modules for ${BUILD_SUBDIR}"
        install_modules "${BUILD_SUBDIR}"
      fi
      echo "Running in subdir: ${BUILD_SUBDIR}"
      pushd "${BUILD_SUBDIR}"

      if [[ "${BUILD_SUBDIR}" == "java-datastore" ]]; then
        # Kokoro integration tests use both JDK 11 and JDK 8. Integration
        # tests require JDK 11 export as JAVA env variable to run cloud datastore
        # emulator (https://cloud.google.com/sdk/docs/release-notes#39300_2022-07-12).
        # For Java 8 environment, we will still run the tests using Java 8 with
        # SUREFIRE_JVM_OPT for Maven surefire plugin:
        # https://maven.apache.org/surefire/maven-surefire-plugin/test-mojo.html#jvm
        if [[ -n "${JAVA11_HOME}"  &&  -n "${JAVA8_HOME}" ]]
        then
          export JAVA=${JAVA11_HOME}/bin/java
          export SUREFIRE_JVM_OPT=-Djvm=${JAVA8_HOME}/bin/java
        fi
      fi

      echo "SUREFIRE_JVM_OPT: ${SUREFIRE_JVM_OPT}"
      echo "INTEGRATION_TEST_ARGS: ${INTEGRATION_TEST_ARGS}"
      if [[ "${FAST_IT_BUILD}" == "true" ]]; then
        # When INTEGRATION_TEST_ARGS narrows the reactor with -pl/--projects,
        # pre-install sibling submodules in parallel (without test compilation
        # so test sources are compiled only once in the verify pass below).
        # When no -pl/--projects filter is present, the verify pass already
        # builds every submodule of BUILD_SUBDIR in a single reactor pass.
        if has_maven_project_filter "${INTEGRATION_TEST_ARGS}"; then
          echo "Installing ${BUILD_SUBDIR} submodules in parallel before targeted verify"
          retry_with_backoff 3 10 \
            mvn install \
              -B -ntp \
              -Pquick-build \
              -P=-clirr-compatibility-check \
              -DtrimStackTrace=false \
              -Dorg.slf4j.simpleLogger.showDateTime=true \
              -Dorg.slf4j.simpleLogger.dateTimeFormat=HH:mm:ss:SSS \
              -Dmaven.test.skip=true \
              -Dmaven.javadoc.skip=true \
              -Dmaven.wagon.http.retryHandler.count=5 \
              -T 1C
        fi

        # Omit --also-make so -pl/--projects in INTEGRATION_TEST_ARGS skips
        # sibling modules (e.g. emulator tests on cloud IT shards), and
        # deactivate clirr-compatibility-check to avoid its forked compile.
        mvn verify -Penable-integration-tests -Pquick-build -P=-clirr-compatibility-check \
          ${INTEGRATION_TEST_ARGS} \
          -B -ntp -fae \
          -DtrimStackTrace=false \
          -Dorg.slf4j.simpleLogger.showDateTime=true \
          -Dorg.slf4j.simpleLogger.dateTimeFormat=HH:mm:ss:SSS \
          -DskipUnitTests=true \
          -Dmaven.wagon.http.retryHandler.count=5 \
          ${SUREFIRE_JVM_OPT}
      else
        mvn verify -Penable-integration-tests -Pquick-build -P=-clirr-compatibility-check \
          --also-make \
          ${INTEGRATION_TEST_ARGS} \
          -B -ntp -fae \
          -DtrimStackTrace=false \
          -Dorg.slf4j.simpleLogger.showDateTime=true \
          -Dorg.slf4j.simpleLogger.dateTimeFormat=HH:mm:ss:SSS \
          -DskipUnitTests=true \
          -Dmaven.wagon.http.retryHandler.count=5 \
          ${SUREFIRE_JVM_OPT}
      fi
      popd
      printf "Finished integration tests for modules:\n%s\n" "${BUILD_SUBDIR}"
    fi
    ;;
  graalvm-presubmit)
    generate_graalvm_presubmit_modules_list
    if [[ "$(release_please_snapshot_pull_request)" == "true" ]]; then
      echo "Not running GraalVM checks -- this is Release Please SNAPSHOT pull request."
    else
      printf "Running GraalVM presubmit checks for:\n%s\n" "${module_list}"
      setup_cloud "$module_list"
      install_modules "$module_list"
      run_graalvm_tests "$module_list"
    fi
    ;;
  graalvm)
    generate_graalvm_modules_list
    if [[ "$(release_please_snapshot_pull_request)" == "true" ]]; then
      echo "Not running GraalVM checks -- this is Release Please SNAPSHOT pull request."
    elif [ ! -z "${module_list}" ]; then
      printf "Running GraalVM checks for:\n%s\n" "${module_list}"
      setup_cloud "$module_list"
      install_modules "$module_list"
      run_graalvm_tests "$module_list"
    else
      echo "Not running GraalVM checks -- No changes in relevant modules"
    fi
    ;;
  graalvm-nightly)
    # The nightly jobs test a fixed list of modules. See graalvm_nightly_modules in common.sh.
    generate_graalvm_nightly_modules_list
    printf "Running nightly GraalVM checks for:\n%s\n" "${module_list}"
    setup_cloud "$module_list"
    install_modules "$module_list"
    run_graalvm_tests "$module_list"
    ;;
  graalvm-single)
    if [[ "$(release_please_snapshot_pull_request)" == "true" ]]; then
      echo "Not running GraalVM checks -- this is Release Please SNAPSHOT pull request."
    # Run tests if:
    # 1. Global overrides require testing all modules (e.g. parent POM, sdk-platform-java, auth)
    # 2. This specific module was modified
    # 3. An upstream dependency of this module was modified (e.g. java-spanner or grpc-gcp-java for java-spanner-jdbc)
    elif ! should_test_all_modules && ! is_module_modified "${BUILD_SUBDIR}" && ! is_upstream_module_modified "${BUILD_SUBDIR}"; then
      echo "${BUILD_SUBDIR} not modified and no upstream dependencies modified, skipping split GraalVM test"
    else
      echo "${BUILD_SUBDIR} (or an upstream dependency) modified, running split GraalVM test"
      echo "Compiling and building all modules for ${BUILD_SUBDIR}"
      install_modules "${BUILD_SUBDIR}"
      echo "Running in subdir: ${BUILD_SUBDIR}"
      pushd "${BUILD_SUBDIR}"
      echo "INTEGRATION_TEST_ARGS: ${INTEGRATION_TEST_ARGS}"
      mvn test -Pnative -Pquick-build \
        --also-make \
        ${INTEGRATION_TEST_ARGS} \
        -B -ntp -fae \
        -DtrimStackTrace=false \
        -Dorg.slf4j.simpleLogger.showDateTime=true \
        -Dorg.slf4j.simpleLogger.dateTimeFormat=HH:mm:ss:SSS

      popd
      printf "Finished GraalVM ITs for modules:\n%s\n" "${BUILD_SUBDIR}"
    fi
    ;;
  lint)
    MODULE_FILTER=""

    if [ -n "${BUILD_SUBDIR}" ] && ( [ -z "${BASE_SHA}" ] || [ -z "${HEAD_SHA}" ] ); then
        echo "BASE_SHA or HEAD_SHA is empty, but BUILD_SUBDIR is set. Running full lint check on ${BUILD_SUBDIR}."
        parse_submodules "${BUILD_SUBDIR}"
        MODULE_FILTER="-pl ${submodules}"
    elif [ -n "${BASE_SHA}" ] && [ -n "${HEAD_SHA}" ]; then
        # On a GitHub Actions PR merge commit, HEAD^1 is the base branch tip and HEAD^2
        # is HEAD_SHA. Two-dot HEAD^1..HEAD works on both full and shallow (depth 2) clones.
        head_commit=$(git rev-parse --verify --quiet "${HEAD_SHA}^{commit}" 2>/dev/null || true)
        head_parent2=$(git rev-parse --verify --quiet HEAD^2 2>/dev/null || true)
        if [[ -n "${GITHUB_ACTIONS:-}" && -n "${GITHUB_BASE_REF:-}" && -n "${head_commit}" && "${head_parent2}" == "${head_commit}" ]]; then
            diff_range="HEAD^1..HEAD"
        elif git merge-base "${BASE_SHA}" "${HEAD_SHA}" >/dev/null 2>&1; then
            diff_range="${BASE_SHA}...${HEAD_SHA}"
        elif git rev-parse --verify --quiet "${BASE_SHA}^{commit}" >/dev/null 2>&1; then
            diff_range="${BASE_SHA}..HEAD"
        elif git rev-parse --verify --quiet HEAD^1 >/dev/null 2>&1; then
            diff_range="HEAD^1..HEAD"
        else
            echo "Cannot compute git diff between BASE_SHA=${BASE_SHA} and HEAD_SHA=${HEAD_SHA}." >&2
            exit 1
        fi

        if [[ -n "${BUILD_SUBDIR}" ]]; then
            changed_file_list=$(git diff --name-only "${diff_range}" -- "${BUILD_SUBDIR}")
        else
            changed_file_list=$(git diff --name-only "${diff_range}")
        fi
        echo "${changed_file_list}"

        changed_modules=()
        while IFS= read -r changed_file; do
            [[ -z "${changed_file}" || "${changed_file}" != *.java ]] && continue

            case "${changed_file}" in
                *samples* | *java-showcase* | *test-proxy*)
                    continue
                    ;;
            esac

            dir=$(dirname "${changed_file}")
            while [ "${dir}" != "." ] && [ ! -f "${dir}/pom.xml" ]; do
                dir=$(dirname "${dir}")
            done

            [ -f "${dir}/pom.xml" ] && [ "${dir}" != "." ] || continue

            # Skip modules not participating in the default formatting reactor:
            case "${dir##*/}" in
                *benchmark* | proto-google-* | proto-data-manager-* | proto-admin-* | \
                proto-ad-manager-* | grpc-google-* | java-grafeas | *-bom | \
                google-cloud-pom-parent | google-cloud-jar-parent | \
                dependency-analyzer | dependency-convergence-check | unmanaged-dependency-check)
                    continue
                    ;;
                *)
                    changed_modules+=("${dir}")
                    ;;
            esac
        done <<< "${changed_file_list}"

        echo "Changed Modules: ${changed_modules[*]}"

        if [ ${#changed_modules[@]} -eq 0 ]; then
            echo "No formatting-eligible Java modules affected. Skipping linter check."
            exit 0
        fi

        unique_modules=$(printf '%s\n' "${changed_modules[@]}" | sort -u | paste -sd ',' -)
        MODULE_FILTER="-pl ${unique_modules}"
        echo "Formatting only changed modules: ${unique_modules}"
    else
        echo "BASE_SHA or HEAD_SHA is empty. Cannot continue linting."
        exit 1
    fi

    # The lint property is to activate the benchmark profile that declares the
    # benchmark module in java-bigquery/benchmark. This module is not needed during
    # other builds or releases.
    mvn -B -ntp \
      -T 1C \
      ${MODULE_FILTER} \
      -Dlint \
      com.spotify.fmt:fmt-maven-plugin:check \
      checkstyle:check@checkstyle
    ;;
  clirr)
    if [[ -n "${BUILD_SUBDIR}" ]]
    then
      echo "Compiling and building all modules for ${BUILD_SUBDIR}"
      install_modules "${BUILD_SUBDIR}"
      echo "Running in subdir: ${BUILD_SUBDIR}"
      pushd "${BUILD_SUBDIR}"
      EXTRA_PROFILE_OPTS=()
    else
      install_modules "sdk-platform-java"
    fi
    mvn -B -ntp \
      -Dfmt.skip=true \
      -Denforcer.skip=true \
      -Dcheckstyle.skip=true \
      clirr:check
    if [[ -n "${BUILD_SUBDIR}" ]]
    then
      echo "restoring directory"
      popd
    fi
    ;;
  samples)
    echo "JOB_TYPE=samples is a no-op; skipping."
    ;;
  *)
    echo "Unknown JOB_TYPE: ${JOB_TYPE}" >&2
    exit 1
    ;;

esac

# Post-build coverage reporting, log coercion, flakybot reporting, target
# cleanup, and setup_cloud() teardown execute via the EXIT trap (finalize_build).
exit 0
