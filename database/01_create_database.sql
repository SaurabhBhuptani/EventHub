-- =============================================================================
-- EventHub: 01_create_database.sql
-- Creates the MySQL 9.7.1 database with utf8mb4 encoding.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS eventhub_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE eventhub_db;
