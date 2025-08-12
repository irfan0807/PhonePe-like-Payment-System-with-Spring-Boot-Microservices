-- Create databases for different services
CREATE DATABASE user_service_db;
CREATE DATABASE wallet_service_db;
CREATE DATABASE payment_service_db;
CREATE DATABASE transaction_service_db;
CREATE DATABASE notification_service_db;
CREATE DATABASE merchant_service_db;

-- Create users for different services
CREATE USER user_service_user WITH PASSWORD 'user_pass';
CREATE USER wallet_service_user WITH PASSWORD 'wallet_pass';
CREATE USER payment_service_user WITH PASSWORD 'payment_pass';
CREATE USER transaction_service_user WITH PASSWORD 'transaction_pass';
CREATE USER notification_service_user WITH PASSWORD 'notification_pass';
CREATE USER merchant_service_user WITH PASSWORD 'merchant_pass';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE user_service_db TO user_service_user;
GRANT ALL PRIVILEGES ON DATABASE wallet_service_db TO wallet_service_user;
GRANT ALL PRIVILEGES ON DATABASE payment_service_db TO payment_service_user;
GRANT ALL PRIVILEGES ON DATABASE transaction_service_db TO transaction_service_user;
GRANT ALL PRIVILEGES ON DATABASE notification_service_db TO notification_service_user;
GRANT ALL PRIVILEGES ON DATABASE merchant_service_db TO merchant_service_user;