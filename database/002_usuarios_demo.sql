SELECT setval(pg_get_serial_sequence('persona', 'id_persona'), COALESCE((SELECT MAX(id_persona) FROM persona), 0) + 1, false);
SELECT setval(pg_get_serial_sequence('rol', 'id_rol'), COALESCE((SELECT MAX(id_rol) FROM rol), 0) + 1, false);
SELECT setval(pg_get_serial_sequence('usuario', 'id_usuario'), COALESCE((SELECT MAX(id_usuario) FROM usuario), 0) + 1, false);

INSERT INTO rol (nombre)
SELECT 'administrador'
WHERE NOT EXISTS (SELECT 1 FROM rol WHERE nombre = 'administrador');

INSERT INTO rol (nombre)
SELECT 'funcionario'
WHERE NOT EXISTS (SELECT 1 FROM rol WHERE nombre = 'funcionario');

INSERT INTO persona (nombre, ci)
SELECT 'Administrador del Sistema', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM persona WHERE ci = 'ADMIN');

INSERT INTO persona (nombre, ci)
SELECT 'Usuario Funcionario', 'USER'
WHERE NOT EXISTS (SELECT 1 FROM persona WHERE ci = 'USER');

SELECT setval(pg_get_serial_sequence('persona', 'id_persona'), COALESCE((SELECT MAX(id_persona) FROM persona), 0) + 1, false);
SELECT setval(pg_get_serial_sequence('rol', 'id_rol'), COALESCE((SELECT MAX(id_rol) FROM rol), 0) + 1, false);

INSERT INTO usuario (username, password, id_persona, id_rol)
SELECT 'admin', 'admin123', p.id_persona, r.id_rol
FROM persona p, rol r
WHERE p.ci = 'ADMIN'
  AND r.nombre = 'administrador'
  AND NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'admin');

INSERT INTO usuario (username, password, id_persona, id_rol)
SELECT 'usuario', 'usuario123', p.id_persona, r.id_rol
FROM persona p, rol r
WHERE p.ci = 'USER'
  AND r.nombre = 'funcionario'
  AND NOT EXISTS (SELECT 1 FROM usuario WHERE username = 'usuario');

SELECT setval(pg_get_serial_sequence('usuario', 'id_usuario'), COALESCE((SELECT MAX(id_usuario) FROM usuario), 0) + 1, false);
