INSERT INTO hotels (id, name, description, address, city, country, postal_code, phone, email, star_rating, status) VALUES
('h1001-uuid-4444-8888-123456789abc', 'The Grand Plaza', 'A luxurious 5-star hotel in the heart of the city.', '100 Main St', 'New York', 'USA', '10001', '+1-555-0100', 'contact@grandplaza.com', 5, 'ACTIVE'),
('h1002-uuid-4444-8888-123456789abc', 'Ocean View Resort', 'Beachfront resort with stunning ocean views.', '200 Beach Blvd', 'Miami', 'USA', '33101', '+1-555-0200', 'info@oceanview.com', 4, 'ACTIVE'),
('h1003-uuid-4444-8888-123456789abc', 'Mountain Retreat', 'Peaceful getaway surrounded by nature.', '300 Pine Ridge Road', 'Denver', 'USA', '80201', '+1-555-0300', 'booking@mountainretreat.com', 3, 'ACTIVE');

-- Insert rooms for 'The Grand Plaza'
INSERT INTO rooms (id, hotel_id, room_number, room_type, floor, capacity, price_per_night, currency, description, status) VALUES
('r2001-uuid-4444-8888-123456789abc', 'h1001-uuid-4444-8888-123456789abc', '101', 'DELUXE', 1, 2, 250.00, 'USD', 'Spacious deluxe room with city view', 'AVAILABLE'),
('r2002-uuid-4444-8888-123456789abc', 'h1001-uuid-4444-8888-123456789abc', '102', 'STANDARD', 1, 2, 150.00, 'USD', 'Comfortable standard room', 'AVAILABLE'),
('r2003-uuid-4444-8888-123456789abc', 'h1001-uuid-4444-8888-123456789abc', '201', 'SUITE', 2, 4, 500.00, 'USD', 'Luxury suite with living area', 'AVAILABLE');

-- Insert rooms for 'Ocean View Resort'
INSERT INTO rooms (id, hotel_id, room_number, room_type, floor, capacity, price_per_night, currency, description, status) VALUES
('r2004-uuid-4444-8888-123456789abc', 'h1002-uuid-4444-8888-123456789abc', '101A', 'STANDARD', 1, 2, 120.00, 'USD', 'Standard room with garden view', 'AVAILABLE'),
('r2005-uuid-4444-8888-123456789abc', 'h1002-uuid-4444-8888-123456789abc', '201A', 'DELUXE', 2, 2, 200.00, 'USD', 'Deluxe room with ocean view', 'AVAILABLE');

-- Insert rooms for 'Mountain Retreat'
INSERT INTO rooms (id, hotel_id, room_number, room_type, floor, capacity, price_per_night, currency, description, status) VALUES
('r2006-uuid-4444-8888-123456789abc', 'h1003-uuid-4444-8888-123456789abc', '10', 'STANDARD', 1, 2, 90.00, 'USD', 'Cozy cabin room', 'AVAILABLE'),
('r2007-uuid-4444-8888-123456789abc', 'h1003-uuid-4444-8888-123456789abc', '11', 'DELUXE', 1, 4, 150.00, 'USD', 'Family cabin room', 'AVAILABLE');

-- Insert room availability for 'The Grand Plaza', Room 101, for the next 3 days
INSERT INTO room_availability (id, room_id, hotel_id, date, status) VALUES
('a3001-uuid-4444-8888-123456789abc', 'r2001-uuid-4444-8888-123456789abc', 'h1001-uuid-4444-8888-123456789abc', CURRENT_DATE, 'AVAILABLE'),
('a3002-uuid-4444-8888-123456789abc', 'r2001-uuid-4444-8888-123456789abc', 'h1001-uuid-4444-8888-123456789abc', CURRENT_DATE + INTERVAL '1 day', 'AVAILABLE'),
('a3003-uuid-4444-8888-123456789abc', 'r2001-uuid-4444-8888-123456789abc', 'h1001-uuid-4444-8888-123456789abc', CURRENT_DATE + INTERVAL '2 day', 'AVAILABLE');
