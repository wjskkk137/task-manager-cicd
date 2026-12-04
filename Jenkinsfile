
pipeline {
    agent {
        label 'windows-java21-agent'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    environment {
        REQUIRED_JAVA_MAJOR = '21'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Toolchain') {
            steps {
                echo 'Checking installed tools...'
                bat 'java -version'
                bat 'mvn -version'
                bat 'git --version'
            }
        }

        stage('Check Java 21') {
            steps {
                script {
                    echo 'Checking Java version...'

                    def javaOutput = bat(
                        returnStdout: true,
                        script: 'java -version 2>&1'
                    ).trim()

                    def matcher = javaOutput =~ /version "(\d+)/

                    if (!matcher.find()) {
                        matcher = javaOutput =~ /openjdk (\d+)/
                    }

                    if (!matcher.find(0)) {
                        error('Could not determine Java version')
                    }

                    int javaMajor = matcher.group(1).toInteger()

                    echo "Detected Java major version: ${javaMajor}"

                    if (javaMajor != env.REQUIRED_JAVA_MAJOR.toInteger()) {
                        error(
                            "Java 21 is required, but Java ${javaMajor} was detected"
                        )
                    }

                    echo 'Java 21 check passed!'
                }
            }
        }

        stage('Build and Verify') {
            steps {
                echo 'Building project and running tests...'
                bat 'mvn -B -ntp clean verify'
            }
        }

        stage('Generate Reports') {
            steps {
                echo 'Generating JaCoCo coverage report...'
                bat 'mvn -B -ntp jacoco:report'
            }
        }
    }

    post {
        always {
            echo 'Publishing test reports...'

            junit(
                testResults: '**/target/surefire-reports/*.xml',
                allowEmptyResults: true
            )

            junit(
                testResults: '**/target/failsafe-reports/*.xml',
                allowEmptyResults: true
            )

            archiveArtifacts(
                artifacts: 'target/site/**',
                allowEmptyArchive: true
            )
        }

        success {
            echo 'Pipeline completed successfully!'

            archiveArtifacts(
                artifacts: 'target/task-manager-1.0.0.jar',
                allowEmptyArchive: true
            )
        }

        failure {
            echo 'Pipeline failed. Check Console Output.'
        }
    }
}