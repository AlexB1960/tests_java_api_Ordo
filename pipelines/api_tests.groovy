timeout(120) {
    node("ansible") {
        currentBuild.description = "JAVA API-tests OrdoCRM(Users_Services)"

        try {
            stage("Checkout") {
                checkout scm
            }

            stage("Build and Clean Docker Image") {
                docker.withRegistry("http://localhost:5005") {
                    // 1. Сборка БЕЗ кэша: каждый раз заново, никаких промежуточных слоев
                    sh "docker build --no-cache --tag api_tests:1.1 ."

                    // 2. Пушим свежий образ в локальный registry
                    sh "docker push api_tests:1.1"

                    // 3. Удаляем "бесхозные" образы (те самые <none>, которые остались от прошлой сборки)
                    // Это НЕ удалит api_tests:1.1 и другие именованные образы
                    sh "docker image prune -f"

                    // 4. Удаляем кэш сборки (Build Cache), который занимал у тебя ~20 ГБ
                    sh "docker builder prune -f"
                }
            }

            dir("api") {
                try {
                    stage("Checkout API Project") {
                        checkout scm
                    }

                    stage("Running api-tests") {
                        // Ansible запустит контейнер и сразу удалит его после тестов
                        ansiblePlaybook playbook: "playbook.yml",
                                extraVars: [
                                        branch : "main",
                                        profile: "api"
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

                    stage("Send notification") {
                        def summary = junit testResults: "**/surefire-reports/*.xml"
                        def statusIcon = (summary.failCount == 0) ? '✅ SUCCESS (ТЕСТЫ ПРОШЛИ)' : '❌ FAILURE (ТЕСТЫ УПАЛИ)'
                        String message = """Test Summary - ${currentBuild.description}
                                           |**$statusIcon — ${env.JOB_NAME} #${env.BUILD_NUMBER}**
                                           |📊 Статистика: Тесты=${summary.totalCount} Прошли=${summary.passCount} Упали=${summary.failCount} Пропущены=${summary.skipCount}
                                           |📦 Allure-отчет: ${env.BUILD_URL}allure"""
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
