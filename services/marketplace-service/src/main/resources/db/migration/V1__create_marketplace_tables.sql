CREATE TABLE sellers (
                         id UUID PRIMARY KEY,
                         external_id VARCHAR(255) NOT NULL UNIQUE,
                         name VARCHAR(255) NOT NULL,
                         status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT chk_seller_status
                             CHECK (status IN ('ACTIVE', 'SUSPENDED', 'INACTIVE'))
);

CREATE TABLE listings (
                          id UUID PRIMARY KEY,
                          external_id VARCHAR(255) NOT NULL UNIQUE,
                          seller_id UUID NOT NULL REFERENCES sellers(id),
                          title VARCHAR(500) NOT NULL,
                          description TEXT NOT NULL,
                          category VARCHAR(255) NOT NULL,
                          brand VARCHAR(255),
                          price NUMERIC(15, 2) NOT NULL,
                          currency VARCHAR(3) NOT NULL,
                          condition SMALLINT NOT NULL,
                          shipping_included BOOLEAN NOT NULL DEFAULT FALSE,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT chk_listing_price CHECK (price >= 0),
                          CONSTRAINT chk_listing_condition CHECK (condition BETWEEN 1 AND 5),

    CONSTRAINT uq_listing_seller UNIQUE (id, seller_id)
);

CREATE TABLE reviews (
                         id UUID PRIMARY KEY,
                         external_id VARCHAR(255) NOT NULL UNIQUE,
                         seller_id UUID NOT NULL REFERENCES sellers(id),
                         listing_id UUID,
                         reviewer_id VARCHAR(255) NOT NULL,
                         rating SMALLINT NOT NULL,
                         text TEXT NOT NULL,
                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5),

                         CONSTRAINT fk_review_listing_seller
                             FOREIGN KEY (listing_id, seller_id)
                                 REFERENCES listings(id, seller_id)
);

CREATE INDEX idx_listings_seller_id ON listings(seller_id);
CREATE INDEX idx_listings_created_at ON listings(created_at);

CREATE INDEX idx_reviews_seller_id ON reviews(seller_id);
CREATE INDEX idx_reviews_listing_id ON reviews(listing_id);
CREATE INDEX idx_reviews_reviewer_id ON reviews(reviewer_id);
CREATE INDEX idx_reviews_created_at ON reviews(created_at);
