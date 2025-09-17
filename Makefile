SHELL := /bin/bash
PHONY: run stoptail build-project clean-project

PROJECT_NAME ?= bank-account-service
SERVICE ?= spark-master-two

start:
	docker-compose --project-name=${PROJECT_NAME} up -d --build

stop:
	docker-compose --project-name=${PROJECT_NAME} down

run:
	bash -c "trap 'make stoptail' EXIT; tail -f -n0 logs/app.json | jq & mvn spring-boot:run"

stoptail:
	ps aux | grep "tail -f -n0 logs/app.json" | grep -v "grep" | awk '{print $$2}' | xargs kill

ssh:
	docker-compose --project-name=${PROJECT_NAME} exec ${SERVICE} bash;

logs:
	docker-compose --project-name=${PROJECT_NAME} logs -f

ps:
	docker-compose --project-name=${PROJECT_NAME} ps

stop-start-logs: stop start logs

build-project:
	docker-compose --project-name=${PROJECT_NAME} run --rm maven mvn clean package

clean-project: 
	-docker kill $$(docker ps -qa -f "name=${PROJECT_NAME}*") 2>/dev/null || true
	-docker rm $$(docker ps -qa -f "name=${PROJECT_NAME}*") 2>/dev/null || true
	-docker rmi -f $$(docker images "${PROJECT_NAME}*" -qa) 2>/dev/null || true
	-docker rmi -f $$(docker images -f 'dangling=true' -qa) 2>/dev/null || true
	-docker network rm $$(docker network ls -q -f "name=${PROJECT_NAME}*") 2>/dev/null || true
	-yes | docker volume prune 2>/dev/null || true
