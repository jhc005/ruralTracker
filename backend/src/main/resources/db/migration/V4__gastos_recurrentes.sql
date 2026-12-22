-- Hasta qué día se han generado ya los gastos de un recurrente. Así, borrar o corregir
-- uno de los gastos generados no hace que vuelva a aparecer.
alter table gasto_recurrente add column generado_hasta date;
