SELECT
CONCAT(first, ' ', IF(middle IS NULL, '', CONCAT(middle, '. ')), last) AS 'name',
CONCAT(usfid, '@usfca.edu') AS 'email',
githubid AS 'github',
GROUP_CONCAT(course, ', ' ORDER BY course) AS 'courses'
FROM faculty_names
NATURAL LEFT OUTER JOIN faculty_github
NATURAL LEFT OUTER JOIN faculty_courses