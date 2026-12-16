pipeline {

    agent any

    options {
        timestamps()
        skipDefaultCheckout(true)
        skipStagesAfterUnstable()
    }

    environment {
        // Cache Maven dan home di dalam workspace agar selalu bisa ditulis
        MAVEN_REPO = "${env.WORKSPACE}/.m2/repository"
        BUILD_HOME = "${env.WORKSPACE}/.home"
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Install Dependencies') {
            agent {
                docker {
                    image 'maven:3.9.11-eclipse-temurin-21'
                    reuseNode true
                    args '-e MAVEN_CONFIG=/tmp/.m2'
                }
            }

            steps {
                sh '''
                    set -e
                    export JAVA_TOOL_OPTIONS="-Duser.home=$BUILD_HOME"

                    echo "=== Installing Dependencies ==="
                    mvn -B -ntp -Dmaven.repo.local="$MAVEN_REPO" clean compile
                '''
            }
        }

        stage('Test') {
            agent {
                docker {
                    image 'maven:3.9.11-eclipse-temurin-21'
                    reuseNode true
                    args '-e MAVEN_CONFIG=/tmp/.m2'
                }
            }

            steps {
                sh '''
                    set -e
                    export JAVA_TOOL_OPTIONS="-Duser.home=$BUILD_HOME"

                    echo "=== Running Tests with Coverage ==="
                    mvn -B -ntp -Dmaven.repo.local="$MAVEN_REPO" verify
                '''
            }

            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
                failure {
                    // Cetak baris yang belum 100% tercakup menurut JaCoCo
                    sh '''
                        [ -f target/site/jacoco/jacoco.xml ] || exit 0
                        echo "=== Baris yang belum tercakup ==="
                        tr '>' '\\n' < target/site/jacoco/jacoco.xml | awk -F'"' '
                            /<sourcefile /  { file = $2 }
                            /<line nr=/ && ($4 > 0 || $8 > 0) {
                                print file ":" $2 "  instruksi terlewat=" $4 "  cabang terlewat=" $8
                            }'
                    '''
                }
            }
        }

        stage('Trivy Security Scan') {
            agent {
                docker {
                    image 'aquasec/trivy:0.74.0'
                    reuseNode true
                    args '''
                        --entrypoint=""
                        -e HOME=/tmp
                        -e XDG_CACHE_HOME=/tmp/.cache
                    '''
                }
            }

            steps {
                sh '''
                    set -e
                    mkdir -p .trivy-cache || true

                    # Pakai cache Maven dari stage Test agar Trivy tidak mengunduh POM
                    # dari Maven Central (kena 429 Too Many Requests)
                    export HOME=/tmp
                    mkdir -p "$HOME/.m2"
                    ln -sfn "$MAVEN_REPO" "$HOME/.m2/repository"

                    trivy --version

                    trivy fs \
                        --cache-dir .trivy-cache \
                        --scanners vuln \
                        --offline-scan \
                        --skip-version-check \
                        --severity HIGH,CRITICAL \
                        --skip-dirs .m2 \
                        --skip-dirs .home \
                        --skip-dirs target \
                        --format sarif \
                        --output trivy-results.sarif \
                        --exit-code 1 \
                        .

                    ls -lh trivy-results.sarif
                '''
            }

            post {
                always {
                    recordIssues(
                        enabledForFailure: true,
                        failOnError: false,
                        tools: [
                            sarif(
                                id: 'trivy',
                                name: 'Trivy Security',
                                pattern: 'trivy-results.sarif'
                            )
                        ]
                    )
                }
            }
        }

        stage('SonarQube Analysis') {
            agent {
                docker {
                    image 'sonarsource/sonar-scanner-cli:latest'
                    reuseNode true
                    args '--network cicd-network'
                }
            }

            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        set -e
                        export SONAR_USER_HOME="$BUILD_HOME/.sonar"

                        sonar-scanner
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 30, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package Application') {
            agent {
                docker {
                    image 'node:24-alpine'
                    reuseNode true
                    args '-u root'
                }
            }

            steps {
                sh '''
                    set -e
                    apk add --no-cache zip unzip

                    rm -f latest-app.zip

                    zip -r latest-app.zip . \
                        -x ".git/*" \
                        -x ".env" \
                        -x ".env.*" \
                        -x ".m2/*" \
                        -x ".home/*" \
                        -x "target/*" \
                        -x "node_modules/*" \
                        -x "src/main/frontend/generated/*" \
                        -x "src/main/bundles/*" \
                        -x "package.json" \
                        -x "package-lock.json" \
                        -x "tsconfig.json" \
                        -x "types.d.ts" \
                        -x "vite.generated.ts" \
                        -x ".scannerwork/*" \
                        -x ".trivy-cache/*" \
                        -x "build.log" \
                        -x "latest-app.zip" \
                        -x "trivy-results.sarif"

                    ls -lh latest-app.zip
                    unzip -l latest-app.zip
                '''
            }
        }

        stage('Publish Application') {
            steps {
                archiveArtifacts(
                    artifacts: 'latest-app.zip',
                    fingerprint: true,
                    allowEmptyArchive: false
                )

                script {
                    def appName = env.JOB_NAME
                        .replaceAll('[^a-zA-Z0-9._-]', '-')
                        .replaceAll('-+', '-')
                        .replaceAll('^-|-$', '')

                    def buildId = env.BUILD_NUMBER

                    echo "Application Name: ${appName}"
                    echo "Build ID: ${buildId}"

                    sh """
                        set -e

                        docker exec cicd-jenkins \
                            mkdir -p \
                            "/var/jenkins_home/userContent/applications/${appName}/${buildId}"

                        docker cp \
                            latest-app.zip \
                            "cicd-jenkins:/var/jenkins_home/userContent/applications/${appName}/${buildId}/latest-app.zip"

                        docker exec cicd-jenkins \
                            ls -lh \
                            "/var/jenkins_home/userContent/applications/${appName}/${buildId}/latest-app.zip"
                    """

                    def jenkinsBaseUrl = env.BUILD_URL
                        .substring(0, env.BUILD_URL.indexOf('/job/'))
                        .replace('localhost', 'host.docker.internal')

                    env.ARTIFACT_URL =
                        "${jenkinsBaseUrl}/userContent/applications/${appName}/${buildId}/latest-app.zip"

                    echo "Artifact URL: ${env.ARTIFACT_URL}"
                }
            }
        }

        stage('Deploy Application') {
            agent {
                docker {
                    image 'curlimages/curl:8.15.0'
                    reuseNode true
                    args '--network cicd-network'
                }
            }

            steps {
                script {
                    echo "Artifact URL: ${env.ARTIFACT_URL}"

                    echo "=== Request Redeployment ==="

                    def redeployResponse = sh(
                        script: '''
                            set -e

                            curl -sS --fail-with-body \
                                -X POST "$URL_REDEPLOY" \
                                -H "Content-Type: application/json" \
                                -d "{
                                    \\"token_access\\": \\"$DEPLOY_TOKEN\\",
                                    \\"website_id\\": \\"$WEBSITE_ID\\",
                                    \\"source_url\\": \\"$ARTIFACT_URL\\",
                                    \\"source_type\\": \\"jenkins\\"
                                }"
                        ''',
                        returnStdout: true
                    ).trim()

                    echo "Redeploy Response:"
                    echo redeployResponse

                    echo "=== Waiting For Deployment ==="

                    def maxAttempts = 120
                    def attempt = 0
                    def deploymentStatus = 'IN_PROGRESS'

                    while (deploymentStatus == 'IN_PROGRESS') {

                        attempt++

                        if (attempt > maxAttempts) {
                            error("Deployment timeout. Status masih IN_PROGRESS setelah ${maxAttempts} attempts.")
                        }

                        sleep time: 5, unit: 'SECONDS'

                        echo "=== Checking Deployment Progress (${attempt}/${maxAttempts}) ==="

                        def progressResponse = sh(
                            script: '''
                                set -e

                                curl -sS --fail-with-body \
                                    -X POST "$URL_PROGRESS" \
                                    -H "Content-Type: application/json" \
                                    -d "{
                                        \\"token_access\\": \\"$DEPLOY_TOKEN\\",
                                        \\"website_id\\": \\"$WEBSITE_ID\\"
                                    }"
                            ''',
                            returnStdout: true
                        ).trim()

                        echo "Progress Response:"
                        echo progressResponse

                        def json = readJSON text: progressResponse

                        deploymentStatus = json?.data?.status
                            ?.toString()
                            ?.toUpperCase()

                        if (!deploymentStatus) {
                            error("Response progress tidak memiliki data.status")
                        }

                        echo "Deployment Status: ${deploymentStatus}"

                        if (deploymentStatus == 'SUCCESS') {
                            echo "✅ DEPLOYMENT SUCCESS"
                            break
                        }

                        if (deploymentStatus == 'FAIL') {
                            def deploymentLog = json?.data?.log ?: 'Deployment failed tanpa log.'

                            echo "========== DEPLOYMENT LOG =========="
                            echo deploymentLog
                            echo "===================================="

                            error("Deployment gagal untuk website ${WEBSITE_ID}")
                        }
                    }
                }
            }
        }
    }

    post {

        always {
            archiveArtifacts(
                artifacts: 'trivy-results.sarif',
                allowEmptyArchive: true
            )
        }

        success {
            echo "✅ PIPELINE SUCCESS"
            echo "📦 Artifact: ${env.ARTIFACT_URL ?: '(not published)'}"
            echo "🚀 Website berhasil dideploy."
        }

        failure {
            echo "❌ PIPELINE FAILED"
            echo "Periksa log stage yang merah / Console Output untuk penyebab gagal."
        }

        unstable {
            echo "⚠️ PIPELINE UNSTABLE"
        }
    }
}
