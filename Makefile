# --------------------------------------------
# Makefile for managing the database container
# --------------------------------------------

include .env
export $(shell sed 's/=.*//' .env)

# Create the container and start the database
db_up:
	docker compose up -d db

# Stop the container
db_down:
	docker compose down

# Restart the container
db_restart:
	docker compose restart db

# Rebuild the container and start the database
db_up_and_build:
	docker compose up -d --build db

# Remove the content of the database
db_clean:
	docker compose exec db sh -c 'psql -U $$POSTGRES_USER -d $$POSTGRES_DB -c "DROP SCHEMA public CASCADE; CREATE SCHEMA public;"'

# Backup the database to a file db/seed/dump.sql
dump:
	docker compose exec db sh -c 'pg_dump -U ${POSTGRES_USER} -d ${POSTGRES_DB} > /docker-entrypoint-initdb.d/dump.sql'

# Restore the database from the file db/seed/dump.sql
restore: db_clean
	docker compose exec db sh -c 'psql -U $$POSTGRES_USER -d $$POSTGRES_DB < /docker-entrypoint-initdb.d/dump.sql'

backend_up:
	docker compose up -d --build backend

frontend_up:
	docker compose up -d --build frontend

push_backend:
	docker buildx build --push \
	  --no-cache \
	  --progress=plain \
	  --platform linux/amd64 \
	  --file backend.Dockerfile \
	  -t ghcr.io/TheMoJd/brestlife-backend:main .

push_frontend:
	docker buildx build --push \
	  --no-cache \
	  --progress=plain \
	  --platform linux/amd64 \
	  --file frontend.Dockerfile \
	  -t ghcr.io/TheMoJd/brestlife-frontend:main .