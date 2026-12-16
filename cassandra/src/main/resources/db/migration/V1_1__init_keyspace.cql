ALTER KEYSPACE example_application_keyspace
WITH replication = {
    'class': 'NetworkTopologyStrategy',
    'datacenter1': ${replication_factor}
}
AND durable_writes = true;