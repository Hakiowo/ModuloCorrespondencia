ALTER TABLE hoja_ruta
    ADD COLUMN IF NOT EXISTS gestion INTEGER;

UPDATE hoja_ruta
SET gestion = EXTRACT(YEAR FROM fecha_registro)::INTEGER
WHERE gestion IS NULL
  AND fecha_registro IS NOT NULL;

UPDATE hoja_ruta
SET gestion = EXTRACT(YEAR FROM CURRENT_DATE)::INTEGER
WHERE gestion IS NULL;

CREATE INDEX IF NOT EXISTS idx_hoja_ruta_gestion_numero
    ON hoja_ruta (gestion, numero_hoja);
