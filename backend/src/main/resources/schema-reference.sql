-- Reference schema matching the legacy JSP app (online_voting_system).
-- Spring Boot JPA (ddl-auto=update) can create/update these automatically.

CREATE DATABASE IF NOT EXISTS online_voting_system;
USE online_voting_system;

CREATE TABLE IF NOT EXISTS admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    registration_id VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS voters (
    voter_id INT AUTO_INCREMENT PRIMARY KEY,
    registration_id VARCHAR(100) NOT NULL UNIQUE,
    aadhaar_number VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    gender VARCHAR(20),
    dob DATE,
    mobile VARCHAR(20),
    email VARCHAR(150) UNIQUE,
    address VARCHAR(500),
    constituency VARCHAR(150),
    photo VARCHAR(255),
    face_encoding LONGTEXT,
    password VARCHAR(255) NOT NULL,
    is_verified INT DEFAULT 0,
    has_voted INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS elections (
    election_id INT AUTO_INCREMENT PRIMARY KEY,
    election_name VARCHAR(200) NOT NULL,
    election_type VARCHAR(100),
    constituency VARCHAR(150),
    start_date DATE,
    end_date DATE,
    status VARCHAR(50),
    results_published INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS candidates (
    candidate_id INT AUTO_INCREMENT PRIMARY KEY,
    election_id INT NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    gender VARCHAR(20),
    dob DATE,
    party_name VARCHAR(150),
    party_symbol VARCHAR(255),
    qualification VARCHAR(200),
    manifesto TEXT,
    photo VARCHAR(255),
    constituency VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS parties (
    party_id INT AUTO_INCREMENT PRIMARY KEY,
    party_name VARCHAR(150) NOT NULL,
    party_symbol VARCHAR(255),
    party_president VARCHAR(150),
    headquarters VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS votes (
    vote_id INT AUTO_INCREMENT PRIMARY KEY,
    voter_id INT NOT NULL,
    candidate_id INT NOT NULL,
    election_id INT NOT NULL,
    vote_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_voter_election UNIQUE (voter_id, election_id)
);

CREATE TABLE IF NOT EXISTS face_data (
    face_id INT AUTO_INCREMENT PRIMARY KEY,
    voter_id INT NOT NULL,
    face_image LONGBLOB
);
