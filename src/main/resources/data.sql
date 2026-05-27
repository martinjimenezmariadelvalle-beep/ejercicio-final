-- H2-compatible: SET REFERENTIAL_INTEGRITY reemplaza a FOREIGN_KEY_CHECKS
SET REFERENTIAL_INTEGRITY FALSE;
TRUNCATE TABLE pregunta;
TRUNCATE TABLE tematica;
TRUNCATE TABLE producto;
SET REFERENTIAL_INTEGRITY TRUE;

-- Tematicas
INSERT INTO tematica (nombre, descripcion) VALUES ('Matemáticas', 'Preguntas sobre álgebra, geometría, cálculo y aritmética');
INSERT INTO tematica (nombre, descripcion) VALUES ('Ciencias', 'Preguntas sobre física, química y biología');
INSERT INTO tematica (nombre, descripcion) VALUES ('Historia', 'Preguntas sobre historia universal y acontecimientos importantes');
INSERT INTO tematica (nombre, descripcion) VALUES ('Lengua', 'Preguntas sobre gramática, ortografía y literatura');
INSERT INTO tematica (nombre, descripcion) VALUES ('Geografía', 'Preguntas sobre países, capitales, ríos y montañas');

-- Preguntas Verdadero/Falso
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, verdadero_correcto)
SELECT 'VF', '2 + 2 es igual a 4', 'La suma de 2+2 es 4', id, '2026-01-15', true FROM tematica WHERE nombre = 'Matemáticas';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, verdadero_correcto)
SELECT 'VF', 'La Tierra es plana', 'La Tierra es un esferoide oblato', id, '2026-01-20', false FROM tematica WHERE nombre = 'Ciencias';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, verdadero_correcto)
SELECT 'VF', 'La capital de Francia es París', 'París es la capital de Francia', id, '2026-02-01', true FROM tematica WHERE nombre = 'Geografía';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, verdadero_correcto)
SELECT 'VF', 'El agua hierve a 90 grados', 'El punto de ebullición del agua es 100°C al nivel del mar', id, '2026-02-10', false FROM tematica WHERE nombre = 'Ciencias';

-- Preguntas Selección Única
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿Cuál es la raíz cuadrada de 144?', '12 es la raíz cuadrada de 144', id, '2026-02-15', '10|11|12|13', '12' FROM tematica WHERE nombre = 'Matemáticas';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿Quién escribió Don Quijote de la Mancha?', 'Miguel de Cervantes escribió esta obra maestra', id, '2026-02-20', 'Lope de Vega|Miguel de Cervantes|Calderón de la Barca|Garcilaso de la Vega', 'Miguel de Cervantes' FROM tematica WHERE nombre = 'Lengua';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿En qué año llegó Colón a América?', 'Cristóbal Colón llegó en 1492', id, '2026-03-01', '1490|1492|1498|1500', '1492' FROM tematica WHERE nombre = 'Historia';

-- Más preguntas Selección Única
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿Cuál es el planeta más grande del sistema solar?', 'Júpiter es el planeta más grande', id, '2026-03-15', 'Marte|Júpiter|Saturno|Neptuno', 'Júpiter' FROM tematica WHERE nombre = 'Ciencias';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿Cuál es el río más largo del mundo?', 'El Amazonas es el río más largo', id, '2026-03-20', 'Amazonas|Nilo|Misisipi|Yangtsé', 'Amazonas' FROM tematica WHERE nombre = 'Geografía';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿Quién pintó la Mona Lisa?', 'Leonardo da Vinci pintó la Mona Lisa', id, '2026-03-25', 'Miguel Ángel|Leonardo da Vinci|Rafael|Donatello', 'Leonardo da Vinci' FROM tematica WHERE nombre = 'Historia';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿Cuánto es 7 × 8?', '7 por 8 es 56', id, '2026-04-01', '48|56|64|72', '56' FROM tematica WHERE nombre = 'Matemáticas';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿Cuál es el océano más grande?', 'El Océano Pacífico es el más grande', id, '2026-04-05', 'Atlántico|Índico|Pacífico|Ártico', 'Pacífico' FROM tematica WHERE nombre = 'Geografía';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿Qué gas respiramos principalmente?', 'El nitrógeno es el gas más abundante en el aire', id, '2026-04-10', 'Oxígeno|Nitrógeno|Dióxido de Carbono|Hidrógeno', 'Nitrógeno' FROM tematica WHERE nombre = 'Ciencias';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opcion_correcta)
SELECT 'SU', '¿En qué año cayó el Muro de Berlín?', 'El Muro de Berlín cayó en 1989', id, '2026-04-15', '1987|1988|1989|1990', '1989' FROM tematica WHERE nombre = 'Historia';

-- Preguntas Selección Múltiple
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opciones_correctas)
SELECT 'SM', '¿Cuáles son números primos?', '2, 3, 5 y 7 son números primos', id, '2026-03-05', '2|4|5|8', '2|5' FROM tematica WHERE nombre = 'Matemáticas';
INSERT INTO pregunta (tipo, enunciado, respuesta, tematica_id, fecha_creacion, opciones, opciones_correctas)
SELECT 'SM', '¿Cuáles son planetas del sistema solar?', 'Júpiter, Marte y Saturno son planetas', id, '2026-03-10', 'Júpiter|Plutón|Marte|Saturno', 'Júpiter|Marte|Saturno' FROM tematica WHERE nombre = 'Ciencias';

-- Productos de ejemplo
INSERT INTO producto (nombre, descripcion, precio) VALUES ('Laptop', 'Laptop de última generación', 1200.00);
INSERT INTO producto (nombre, descripcion, precio) VALUES ('Teclado', 'Teclado mecánico RGB', 85.50);
INSERT INTO producto (nombre, descripcion, precio) VALUES ('Ratón', 'Ratón inalámbrico ergonómico', 45.99);
INSERT INTO producto (nombre, descripcion, precio) VALUES ('Monitor', 'Monitor 27 pulgadas 4K', 350.00);
INSERT INTO producto (nombre, descripcion, precio) VALUES ('Auriculares', 'Auriculares Bluetooth con cancelación de ruido', 129.90);
INSERT INTO producto (nombre, descripcion, precio) VALUES ('Webcam', 'Cámara web HD 1080p', 65.00);
