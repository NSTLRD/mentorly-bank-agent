CREATE TABLE account (
  customer_id VARCHAR(50) PRIMARY KEY,
  balance     DECIMAL(12,2) NOT NULL,
  version     BIGINT DEFAULT 0 NOT NULL
);

CREATE TABLE movement (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  customer_id VARCHAR(50)   NOT NULL,
  description VARCHAR(200)  NOT NULL,
  amount      DECIMAL(12,2) NOT NULL
);
