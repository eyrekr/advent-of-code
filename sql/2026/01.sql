    SELECT product(id)::BIGINT AS part1
    FROM (
        SELECT id
        FROM read_csv('01.txt', header = false, columns = {'id': 'BIGINT'})
        GROUP BY id
        ORDER BY COUNT(*) DESC, id DESC
        LIMIT 3
    );

SELECT product(id)::BIGINT AS part2
FROM (
    SELECT id
    FROM read_csv('01.txt', header = false, columns = {'id': 'BIGINT'})
    GROUP BY id
    ORDER BY COUNT(*) ASC, id DESC
    LIMIT 3
);
