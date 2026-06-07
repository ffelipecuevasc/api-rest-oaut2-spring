CREATE TABLE respuestas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mensaje TEXT NOT NULL,
    autor VARCHAR(255) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL,
    solucion BOOLEAN DEFAULT FALSE,
    topico_id BIGINT,
    CONSTRAINT fk_topico FOREIGN KEY (topico_id) REFERENCES topicos(id) ON DELETE CASCADE
);