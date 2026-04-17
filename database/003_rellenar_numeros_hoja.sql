WITH base AS (
    SELECT COALESCE(MAX(numero_hoja), 0) AS max_numero
    FROM hoja_ruta
    WHERE numero_hoja IS NOT NULL
),
pendientes AS (
    SELECT id_hoja_ruta,
           ROW_NUMBER() OVER (ORDER BY fecha_registro, id_hoja_ruta) AS orden
    FROM hoja_ruta
    WHERE numero_hoja IS NULL
)
UPDATE hoja_ruta h
SET numero_hoja = base.max_numero + pendientes.orden
FROM base, pendientes
WHERE h.id_hoja_ruta = pendientes.id_hoja_ruta;
