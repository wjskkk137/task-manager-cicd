
/*
 * Jenkinsfile — Лабораторная работа №4, вариант 1.
 * Проект: task-manager-cicd (Java 21, Maven, JUnit 5, JaCoCo).
 *
 * Индивидуальное задание:
 * отдельный этап проверки версии Java 21.
 */

@NonCPS
int parseJavaMajor(String text, String pattern) {
    def matcher = (text =~ pattern)

    if (!matcher.find()) {
        return -1
    }

    int first = Integer.parseInt(matcher.group(1))

    // Старый формат версий Java 8 и ниже
    if (first == 1 && matcher.group(2) != null) {
        return Integer.parseInt(matcher.group(2))
    }

    return first
}

pipeline {
    agent {
        label 'windows-java21-agent'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        REQUIRED_JAVA_MAJOR = '21'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Получение исходного кода из Git'
                checkout scm
            }
        }

        stage('Toolchain') {
            steps {
                echo 'Проверка Java'
                bat 'java -version'

                echo 'Проверка Maven'
                bat 'mvn -version'

                echo 'Проверка Git'
                bat 'git --version'
            }
        }

        stage('Check Java 21') {
            steps {
                script {
                    int required = Integer.parseInt(env.REQUIRED_JAVA_MAJOR)

                    String javaOut = bat(
                        returnStdout: true,
                        script: '@java -version 2>&1'
                    ).trim()

                    String mvnOut = bat(
                        returnStdout: true,
                        script: '@mvn -version 2>&1'
                    ).trim()

                    int javaMajor = parseJavaMajor(
                        javaOut,
                        /version "(\d+)(?:\.(\d+))?/
                    )

                    int mvnJava = parseJavaMajor(
                        mvnOut,
                        /Java version: (\d+)(?:\.(\d+))?/
                    )

                    echo "Требуемая версия Java: ${required}"
                    echo "Java по команде java -version: ${javaMajor}"
                    echo "Java, используемая Maven: ${mvnJava}"

                    if (javaMajor == -1 || mvnJava == -1) {
                        error 'Не удалось определить версию Java.'
                    }

                    if (javaMajor != required) {
                        error "Требуется Java ${required}, найдена ${javaMajor}."
                    }

                    if (mvnJava != required) {
                        error "Maven использует Java ${mvnJava}, требуется ${required}."
                    }

                    echo "Проверка Java ${required} успешно пройдена."
                }
            }
        }

        stage('Build and Verify') {
            steps {
                echo 'Запуск полной проверки проекта'
                bat 'mvn -B -ntp clean verify'
            }
        }

        stage('Generate Reports') {
            steps {
                echo 'Формирование HTML-отчёта Surefire'
                bat 'mvn -B -ntp surefire-report:report-only'

                echo 'Формирование HTML-отчёта JaCoCo'
                bat 'mvn -B -ntp jacoco:report'
            }
        }
    }

    post {
        always {
            junit(
                allowEmptyResults: true,
                testResults: 'target/surefire-reports/TEST-*.xml,target/failsafe-reports/TEST-*.xml'
            )

            archiveArtifacts(
                artifacts: 'target/surefire-reports/**,target/failsafe-reports/**,target/site/**',
                allowEmptyArchive: true
            )
        }

        success {
            archiveArtifacts(
                artifacts: 'target/task-manager-1.0.0.jar',
                fingerprint: true
            )
        }

        failure {
            echo 'Pipeline завершился с ошибкой.'
            echo 'Необходимо изучить Console Output и отчёты.'
        }

        unstable {
            echo 'Pipeline имеет статус UNSTABLE.'
            echo 'Необходимо проверить результаты тестирования.'
        }
    }
}