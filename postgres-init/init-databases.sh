#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    -- Crear bases de datos si no existen
    SELECT 'CREATE DATABASE auth_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'auth_db')\gexec
    SELECT 'CREATE DATABASE dealer_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'dealer_db')\gexec
    SELECT 'CREATE DATABASE inventory_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'inventory_db')\gexec
    SELECT 'CREATE DATABASE lead_db' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'lead_db')\gexec
EOSQL

echo "Bases de datos creadas correctamente."