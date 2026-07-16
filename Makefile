.PHONY: build test run-coordinator run-worker docker-up docker-down clean
build:
	@mkdir -p out
	javac -d out $$(find src/main/java -name '*.java')
test: build
	javac -cp out -d out $$(find src/test/java -name '*.java')
	java -ea -cp out com.geetha.taskqueue.TaskQueueTest
run-coordinator: build
	java -cp out com.geetha.taskqueue.CoordinatorApplication
run-worker: build
	java -cp out com.geetha.taskqueue.WorkerApplication
docker-up:
	docker compose up --build --scale worker=3
docker-down:
	docker compose down
clean:
	rm -rf out
