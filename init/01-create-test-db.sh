#!/bin/bash
mysql -u root -p"${MYSQL_ROOT_PASSWORD}" <<-EOSQL
  CREATE DATABASE IF NOT EXISTS vizit_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
  GRANT ALL PRIVILEGES ON vizit_test.* TO '${MYSQL_USER}'@'%';
  FLUSH PRIVILEGES;
EOSQL
