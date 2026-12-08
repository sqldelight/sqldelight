CREATE TABLE myTable(
  data TEXT NOT NULL,
  jsonbData BLOB NOT NULL,
  otherData TEXT,
  number INTEGER NOT NULL
);

SELECT *
FROM myTable
WHERE
  data -> 'sup' AND
  data ->> 'sup' AND
  jsonbData -> 'sup' AND
  jsonbData ->> 'sup' AND
--error[col 2]: Left side of json expression must be a text or blob column.
  number -> 'sup' AND
--error[col 2]: Left side of json expression must be a text or blob column.
  number ->> 'sup'
;

SELECT
  jsonb(data),
  jsonb_array(1, 'two', 3.0),
  jsonb_insert(jsonbData, '$.a', 1),
  jsonb_replace(jsonbData, '$.a', 2),
  jsonb_set(jsonbData, '$.a', 3),
  jsonb_object('a', 1, 'b', 'two'),
  jsonb_patch(jsonbData, '{"c": 4}'),
  jsonb_remove(jsonbData, '$.a'),
  jsonb_extract(jsonbData, '$.a'),
  jsonb_group_array(data),
  jsonb_group_object('k', data),
  json(jsonbData),
  json_valid(jsonbData),
  json_error_position(jsonbData)
FROM myTable;

SELECT myTable.data, json_each.key, json_each.value
FROM myTable, json_each(myTable.jsonbData)
WHERE json_each.type = 'text';

SELECT myTable.data, tree.fullkey, tree.atom
FROM myTable, json_tree(myTable.jsonbData, '$.items') AS tree
WHERE tree.atom IS NOT NULL;

SELECT
  group_concat(data, ', ' ORDER BY data) FILTER (WHERE number > 0),
  row_number() OVER (ORDER BY number)
FROM myTable;

UPDATE myTable
SET otherData = subquery.data -> 'sup'
FROM (SELECT number, data FROM myTable) subquery
WHERE subquery.number = myTable.number;

UPDATE myTable
SET data = jsonbData -> newData
FROM (
  SELECT 'sup' AS newData
)
WHERE data = '';

