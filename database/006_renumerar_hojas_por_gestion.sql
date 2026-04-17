WITH numeradas AS (
    SELECT id_hoja_ruta,
           ROW_NUMBER() OVER (
               PARTITION BY gestion
               ORDER BY fecha_registro, id_hoja_ruta
           ) AS nuevo_numero
    FROM hoja_ruta
    WHERE gestion IS NOT NULL
)
UPDATE hoja_ruta h
SET numero_hoja = numeradas.nuevo_numero
FROM numeradas
WHERE h.id_hoja_ruta = numeradas.id_hoja_ruta;
