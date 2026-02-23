-- Hotel Management user
CREATE USER hotel_user WITH PASSWORD 'hotelPwd';
CREATE DATABASE hotel_db OWNER hotel_user;
GRANT ALL PRIVILEGES ON DATABASE hotel_db TO hotel_user;

-- Customer user
CREATE USER customer_user WITH PASSWORD 'customerPwd';
CREATE DATABASE customer_db OWNER customer_user;
GRANT ALL PRIVILEGES ON DATABASE customer_db TO customer_user;

-- Reservation user
CREATE USER reservation_user WITH PASSWORD 'reservationPwd';
CREATE DATABASE reservation_db OWNER reservation_user;
GRANT ALL PRIVILEGES ON DATABASE reservation_db TO reservation_user;

-- Payment user
CREATE USER payment_user WITH PASSWORD 'paymentPwd';
CREATE DATABASE payment_db OWNER payment_user;
GRANT ALL PRIVILEGES ON DATABASE payment_db TO payment_user;

-- Notification user
CREATE USER notification_user WITH PASSWORD 'notificationPwd';
CREATE DATABASE notification_db OWNER notification_user;
GRANT ALL PRIVILEGES ON DATABASE notification_db TO notification_user;
