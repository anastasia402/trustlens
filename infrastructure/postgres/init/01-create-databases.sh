#!/usr/bin/env bash

set -euo pipefail

create_database() {
    local database="$1"
    local username="$2"
    local password="$3"

    psql \
        --username "$POSTGRES_USER" \
        --dbname postgres \
        --set ON_ERROR_STOP=1 \
        --set db="$database" \
        --set usr="$username" \
        --set pwd="$password" <<'SQL'

CREATE ROLE :"usr" WITH LOGIN PASSWORD :'pwd';

CREATE DATABASE :"db" OWNER :"usr";

REVOKE ALL ON DATABASE :"db" FROM PUBLIC;

GRANT CONNECT ON DATABASE :"db" TO :"usr";

SQL

    echo "Database initialized: $database"
}

create_database auth_db auth_user "$AUTH_DB_PASSWORD"

create_database marketplace_db marketplace_user "$MARKETPLACE_DB_PASSWORD"

create_database risk_db risk_user "$RISK_DB_PASSWORD"

create_database investigation_db investigation_user "$INVESTIGATION_DB_PASSWORD"

create_database notification_db notification_user "$NOTIFICATION_DB_PASSWORD"
