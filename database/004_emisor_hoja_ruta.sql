ALTER TABLE hoja_ruta
    ADD COLUMN IF NOT EXISTS id_usuario_emisor BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.table_constraints
        WHERE constraint_name = 'fk_hoja_ruta_usuario_emisor'
          AND table_name = 'hoja_ruta'
    ) THEN
        ALTER TABLE hoja_ruta
            ADD CONSTRAINT fk_hoja_ruta_usuario_emisor
                FOREIGN KEY (id_usuario_emisor) REFERENCES usuario (id_usuario);
    END IF;
END $$;

UPDATE hoja_ruta h
SET id_usuario_emisor = d.id_remitente
FROM documento doc
JOIN derivacion d ON d.id_documento = doc.id_documento
WHERE h.id_documento = doc.id_documento
  AND h.id_usuario_emisor IS NULL
  AND d.fecha_envio = (
      SELECT MAX(d2.fecha_envio)
      FROM derivacion d2
      WHERE d2.id_documento = doc.id_documento
  );

UPDATE hoja_ruta h
SET id_usuario_emisor = doc.id_usuario_creador
FROM documento doc
WHERE h.id_documento = doc.id_documento
  AND h.id_usuario_emisor IS NULL;
