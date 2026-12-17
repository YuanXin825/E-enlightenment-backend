UPDATE course_resources
SET embed_url = embed_url || '&high_quality=1'
WHERE provider = 'BILIBILI'
  AND embed_url IS NOT NULL
  AND embed_url NOT LIKE '%high_quality=%';
