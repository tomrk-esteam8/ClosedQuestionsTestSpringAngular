CREATE TABLE tests (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(30) NOT NULL,
  pass_code VARCHAR(30) NOT NULL UNIQUE,
  email VARCHAR(50) NOT NULL
);

CREATE TABLE questions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  test_id BIGINT NOT NULL,
  text TEXT NOT NULL,
  correct_count INT NOT NULL,
  CONSTRAINT fk_questions_test FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE
);

CREATE TABLE answer_options (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  question_id BIGINT NOT NULL,
  option_number INT NOT NULL,
  text TEXT NOT NULL,
  correct BOOLEAN NOT NULL,
  CONSTRAINT fk_answer_options_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

CREATE TABLE question_images (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  question_id BIGINT NOT NULL UNIQUE,
  file_name VARCHAR(255) NOT NULL,
  content_type VARCHAR(100) NOT NULL,
  size_bytes BIGINT NOT NULL,
  CONSTRAINT fk_question_images_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

CREATE TABLE results (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  test_id BIGINT NOT NULL,
  test_name VARCHAR(50) NOT NULL,
  student_first_name VARCHAR(50) NOT NULL,
  student_last_name VARCHAR(50) NOT NULL,
  class_name VARCHAR(30) NOT NULL,
  email VARCHAR(50) NOT NULL,
  started_at TIMESTAMP NOT NULL,
  finished_at TIMESTAMP NOT NULL,
  external_ip VARCHAR(45) NOT NULL,
  internal_ip VARCHAR(45) NOT NULL,
  score INT NOT NULL,
  max_score INT NOT NULL,
  percent DECIMAL(5,2) NOT NULL
);

CREATE TABLE result_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  result_id BIGINT NOT NULL,
  question_id BIGINT NOT NULL,
  scored INT NOT NULL,
  max_score INT NOT NULL,
  CONSTRAINT fk_result_items_result FOREIGN KEY (result_id) REFERENCES results(id) ON DELETE CASCADE
);

INSERT INTO tests (name, pass_code, email) VALUES ('Klasa 3L', '3ltest', 'mail@mail.pl');
INSERT INTO questions (test_id, text, correct_count) VALUES (1, 'Jaka to funkcja', 1);
INSERT INTO answer_options (question_id, option_number, text, correct) VALUES (1, 1, 'Opcja uwierzetelniania', FALSE);
INSERT INTO answer_options (question_id, option_number, text, correct) VALUES (1, 2, 'Opcja kasowania', TRUE);
INSERT INTO answer_options (question_id, option_number, text, correct) VALUES (1, 3, 'Opcja dublowania', FALSE);
INSERT INTO answer_options (question_id, option_number, text, correct) VALUES (1, 4, 'Opcja chowania', FALSE);
INSERT INTO answer_options (question_id, option_number, text, correct) VALUES (1, 5, 'Opcja reedowania', FALSE);
