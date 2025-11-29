-- Create pair_requests table
CREATE TABLE pair_requests (
    request_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    requester_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    requested_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_pair_request UNIQUE (requester_id, requested_id),
    CONSTRAINT no_self_pairing CHECK (requester_id != requested_id)
);

-- Create pairs table
CREATE TABLE pairs (
    pair_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_a_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    user_b_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    CONSTRAINT unique_pair UNIQUE (user_a_id, user_b_id),
    CONSTRAINT no_self_pair CHECK (user_a_id != user_b_id)
);

-- Create index to quickly find active pairs for a user
CREATE INDEX idx_pairs_user_a ON pairs(user_a_id) WHERE is_active = true;
CREATE INDEX idx_pairs_user_b ON pairs(user_b_id) WHERE is_active = true;

-- Create index for pending requests
CREATE INDEX idx_pair_requests_requested ON pair_requests(requested_id) WHERE status = 'PENDING';
CREATE INDEX idx_pair_requests_requester ON pair_requests(requester_id) WHERE status = 'PENDING';
