pipeline {
    agent any
    tools {
        maven 'Maven'
        jdk 'jdk17'
    }
    environment {
        APP_NAME     = 'UssdService'
        DEPLOY_DIR   = '/opt/ussd-service'   // safer than Jenkins workspace
        SERVICE_NAME = 'ussdservice'
    }
    stages {
        stage('Checkout') {
            steps {
                git branch: 'main', url: 'https://github.com/yashbgp4/UssdService.git'
            }
        }

        stage('Build') {
            steps {
                sh 'java -version'
                sh 'mvn clean package -DskipTests'
            }
        }

        stage('Deploy') {
            steps {
                sh '''
                echo "Stopping old service..."
                sudo systemctl stop ${SERVICE_NAME} || true

                echo "Finding latest JAR..."
                JAR_FILE=$(ls -t target/*.jar | head -n1)
                echo "Latest JAR is: $JAR_FILE"

                echo "Deploying new JAR..."
                sudo mkdir -p ${DEPLOY_DIR}
                sudo cp "$JAR_FILE" ${DEPLOY_DIR}/${APP_NAME}.jar

                echo "Restarting service..."
                sudo systemctl start ${SERVICE_NAME}
                sudo systemctl status ${SERVICE_NAME} --no-pager
                '''
            }
        }
    }

    post {
        always {
            echo '✅ Pipeline execution completed!!!!'
        }

        success {
            emailext(
                subject: "✅ SUCCESS: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                mimeType: 'text/html',
                to: 'yashbgp4@gmail.com,m.sakthideveloper@gmail.com',
                body: """
                <!DOCTYPE html>
                <html>
                <head>
                <style>
                    body { font-family: Arial, sans-serif; background-color: #f7f9fc; padding: 20px; }
                    .container { background: white; padding: 20px; border-radius: 6px; }
                    .header { font-size: 22px; font-weight: bold; margin-bottom: 10px; }
                    .success { color: green; font-weight: bold; }
                    .summary { background: #f1f5f8; padding: 10px; font-family: monospace; border-radius: 4px; }
                    .footer { font-size: 12px; color: #999; margin-top: 20px; }
                </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">USSD Service Deployment Report</div>
                        <p><strong>Job:</strong> ${env.JOB_NAME}<br/>
                        <strong>Build Number:</strong> #${env.BUILD_NUMBER}<br/>
                        <strong>Status:</strong> <span class="success">Build Successful</span></p>

                        <div class="summary">
                            ✔ Git checkout<br/>
                            ✔ Maven build (tests skipped)<br/>
                            ✔ JAR packaged<br/>
                            ✔ Service restarted<br/>
                        </div>

                        <p><strong>Service:</strong> <a href="https://wcrm.rumango.com/" target="_blank">Open USSD Portal</a></p>
                        <p><strong>Build Job URL:</strong> <a href="${env.BUILD_URL}">${env.BUILD_URL}</a></p>

                        <p class="footer">Powered by Rumango LLC</p>
                    </div>
                </body>
                </html>
                """
            )
            echo '✅ USSD Service deployed successfully!'
        }

        failure {
            emailext(
                subject: "❌ FAILED: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                mimeType: 'text/html',
                to: 'yashbgp4@gmail.com,m.sakthideveloper@gmail.com',
                body: """
                <!DOCTYPE html>
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2 style="color: #F44336;">🚨 Deployment Failed</h2>
                    <p><strong>Job:</strong> ${env.JOB_NAME}</p>
                    <p><strong>Build Number:</strong> ${env.BUILD_NUMBER}</p>
                    <p><strong>Branch:</strong> ${env.GIT_BRANCH}</p>
                    <p><strong>URL:</strong> <a href="${env.BUILD_URL}">${env.BUILD_URL}</a></p>
                    <p>Please check the Jenkins console logs for more details.</p>
                </body>
                </html>
                """
            )
            echo '❌ Deployment failed. Check logs.'
        }
    }
}
