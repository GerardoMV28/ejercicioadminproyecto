pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    environment {
        MAVEN_OPTS = '-Xmx1024m'
    }

    stages {
        stage('1. Checkout') {
            steps {
                checkout scm
            }
        }

        stage('2. Build, Pruebas Surefire y Cobertura JaCoCo') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'chmod +x mvnw && ./mvnw clean test -pl Ejercicio5MyAPIGestor,Ejercicio5Cliente -B'
                    } else {
                        bat 'mvnw.cmd clean test -pl Ejercicio5MyAPIGestor,Ejercicio5Cliente -B'
                    }
                }
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('3. Calidad y Seguridad SAST / Misconfig') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'trivy fs . --scanners secret,misconfig --severity CRITICAL,HIGH --exit-code 1'
                    } else {
                        bat 'trivy fs . --scanners secret,misconfig --severity CRITICAL,HIGH --exit-code 1'
                    }
                }
            }
        }

        stage('4. Validación IaC (Terraform)') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                          terraform fmt -check -recursive infra/terraform
                          for m in railway observability config-as-code; do
                            (cd infra/terraform/$m && terraform init -backend=false && terraform validate)
                          done
                        '''
                    } else {
                        bat '''
                          terraform fmt -check -recursive infra/terraform
                          cd infra/terraform/config-as-code && terraform init -backend=false && terraform validate
                        '''
                    }
                }
            }
        }

        stage('5. Empaquetado Docker') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'docker build -t admin-proyectos-backend:latest ./Ejercicio5MyAPIGestor'
                        sh 'docker build -t admin-proyectos-frontend:latest ./Ejercicio5Cliente'
                    } else {
                        bat 'docker build -t admin-proyectos-backend:latest ./Ejercicio5MyAPIGestor'
                        bat 'docker build -t admin-proyectos-frontend:latest ./Ejercicio5Cliente'
                    }
                }
            }
        }
    }
}
