.PHONY: up down down-v logs logs-backend logs-frontend backend frontend test-backend test-frontend clean db-shell redis-shell help

help: ## Show this help message
	@echo ============================================
	@echo   GateZy - Development Commands
	@echo ============================================
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | sort | awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-18s\033[0m %s\n", $$1, $$2}'

up: ## Start all services with Docker Compose
	docker-compose up -d --build

down: ## Stop all services
	docker-compose down

down-v: ## Stop all services and remove volumes
	docker-compose down -v

logs: ## Follow logs from all services
	docker-compose logs -f

logs-backend: ## Follow backend logs only
	docker-compose logs -f backend

logs-frontend: ## Follow frontend logs only
	docker-compose logs -f frontend

backend: ## Run backend locally (dev profile)
	cd backend && ./gradlew bootRun --args='--spring.profiles.active=dev'

frontend: ## Run frontend locally
	cd frontend && npm run dev

test-backend: ## Run backend tests
	cd backend && ./gradlew test

test-frontend: ## Run frontend lint and build check
	cd frontend && npm run lint && npm run build

clean: ## Clean all build artifacts
	cd backend && ./gradlew clean
	cd frontend && rm -rf node_modules dist .vite

db-shell: ## Open PostgreSQL shell
	docker-compose exec postgres psql -U $${DB_USER:-gatezy_user} -d $${DB_NAME:-gatezy_db}

redis-shell: ## Open Redis CLI
	docker-compose exec redis redis-cli -a $${REDIS_PASSWORD:-gatezy_redis}
