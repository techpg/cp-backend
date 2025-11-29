-- V2__Add_Dummy_User.sql
-- TEMPORARY: Insert a dummy user to test the API
-- The ID must match the one hardcoded in JwtAuthenticationFilter.java ("dummy-user-id" is not a valid UUID, so we need to fix the filter first or use a valid UUID here)

-- Let's use a valid UUID for the dummy user and update the filter to match.
INSERT INTO users (user_id, email, name, avatar_url)
VALUES ('00000000-0000-0000-0000-000000000000', 'test@example.com', 'Test User', 'https://via.placeholder.com/150')
ON CONFLICT (user_id) DO NOTHING;
