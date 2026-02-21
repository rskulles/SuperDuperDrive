
DELETE
FROM credentials c
    USING users u
WHERE c.userid = u.userid
  AND u.username IN ('LFT','UT','RT', 'tuser');

DELETE
FROM notes n
    USING users u
WHERE n.userid = u.userid
  AND u.username IN ('LFT', 'UT', 'RT', 'tuser');

DELETE
FROM files f
    USING users u
WHERE f.userid = u.userid
  AND u.username IN ('LFT', 'UT', 'RT','tuser');

DELETE
FROM users
WHERE username IN ('LFT', 'UT', 'RT', 'tuser');