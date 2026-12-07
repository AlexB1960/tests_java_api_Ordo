timeout(240) {
    node("ansible") {
        currentBuild.description = "JAVA API-tests OrdoCRM (Users_Services)"

        try {
            stage("Checkout") {
                checkout scm
            }

            def profile = "users"   // ← единственное место, где задаётся значение
            //env.PROFILE = profile          // теперь это переменная окружения агента

            stage("Build and Clean Docker Image") {
                // Определяем полное имя образа - localhost:5005/api_tests:users   1.1
                def registryUrl = "localhost:5005"
                def imageName = "api_tests"
                def fullImageTag = "${registryUrl}/${imageName}:$profile"  //1.1  ${env.PROFILE}

                docker.withRegistry("http://${registryUrl}") {
                    // Собираем с полным тегом
                    sh "docker build --no-cache --tag ${fullImageTag} ."

                    // Пушим именно этот полный тег
                    sh "docker push ${fullImageTag}"

                    // Теперь prune удалит только мусор, а созданный образ останется
                    sh "docker image prune -f"
                    sh "docker builder prune -f"
                }
            }

            dir("$profile") {
                try {
                    stage("Checkout API Project") {
                        checkout scm
                    }

                    stage("Running api-tests") {
                        // Ansible запустит контейнер и сразу удалит его после тестов
                        ansiblePlaybook playbook: "playbook.yml",
                                extraVars: [
                                        branch : "main",
                                        profile: "$profile" //${env.PROFILE}
                                ]
                    }

                    stage("Allure report") {
                        sh "tar -czf allure-results.tar.gz -C allure-results ."
                        archiveArtifacts artifacts: "*.tar.gz",
                                allowEmptyArchive: true,
                                fingerprint: true,
                                onlyIfSuccessful: true
                        allure(
                                results: [[path: "allure-results"]],
                                disabled: false,
                                reportBuildPolicy: "ALWAYS"
                        )
                    }

                    stage("Send notification") {  //${currentBuild.description}
                        def summary = junit testResults: "**/surefire-reports/*.xml"
                        def statusIcon = (summary.failCount == 0) ? '✅ SUCCESS (ТЕСТЫ ПРОШЛИ)' : '❌ FAILURE (ТЕСТЫ УПАЛИ)'
                        String message = """
                                           |**$statusIcon — ${env.JOB_NAME} #${env.BUILD_NUMBER}**
                                           |📊 Статистика: Тесты=${summary.totalCount} Прошли=${summary.passCount} Упали=${summary.failCount} Пропущены=${summary.skipCount}
                                           |📦 Можно открыть по ссылке [Allure-отчет](${env.BUILD_URL}allure) с тестами."""
                                .stripMargin()

                        withCredentials([string(credentialsId: "mattermost-webhook", variable: "WEBHOOK")]) {
                            httpRequest consoleLogResponseBody: true,
                                    contentType: "APPLICATION_JSON",
                                    httpMode: "POST",
                                    requestBody: "{\"text\":\"$message\",\"username\":\"Jenkins\"}",
                                    url: "${env.WEBHOOK}"
                        }
                    }
                } finally {
                    deleteDir()
                }
            }
        } finally {
            cleanWs(deleteDirs: true)
        }
    }
}
