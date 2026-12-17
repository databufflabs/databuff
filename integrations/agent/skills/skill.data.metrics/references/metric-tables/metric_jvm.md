# metric_jvm

查询前须已具备本 Skill 的公共窗口和指标参数规则；tags 用于 wheres/groupBy，fields 用于聚合，字段大小写原样保留。

- `metric_jvm`
  - tags: `instance`, `service`, `service_id`, `service_instance`, `tag_host`
  - fields: `thread_count`, `cpu_load_process`, `cpu_load_system`, `gc_eden_size`, `gc_major_collection_count`, `gc_major_collection_time`, `gc_metaspace_size`, `gc_minor_collection_count`, `gc_minor_collection_time`, `gc_old_gen_size`, `gc_survivor_size`, `buffer_pool_direct_capacity`, `buffer_pool_direct_count`, `buffer_pool_direct_used`, `buffer_pool_mapped_capacity`, `buffer_pool_mapped_count`, `buffer_pool_mapped_used`, `loaded_classes_count`, `memory_heap_committed`, `memory_heap_init`, `memory_heap_max`, `memory_heap_used`, `memory_heap_free`, `memory_heap_pct`, `memory_noheap_committed`, `memory_noheap_init`, `memory_noheap_max`, `memory_noheap_used`
