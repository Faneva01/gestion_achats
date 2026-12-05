-- À exécuter une seule fois avec un compte administrateur PostgreSQL :
--   sudo -u postgres psql -f database/init.sql
CREATE USER gestionachats WITH PASSWORD 'gestionachats';
CREATE DATABASE gestionachats OWNER gestionachats;
GRANT ALL PRIVILEGES ON DATABASE gestionachats TO gestionachats;
