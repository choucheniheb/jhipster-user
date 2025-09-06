package org.fleetmanagement.user.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import java.util.List;
import org.fleetmanagement.user.domain.Role;
import org.fleetmanagement.user.repository.RoleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.scheduling.annotation.Async;

/**
 * Spring Data Elasticsearch repository for the {@link Role} entity.
 */
public interface RoleSearchRepository extends ElasticsearchRepository<Role, Long>, RoleSearchRepositoryInternal {}

interface RoleSearchRepositoryInternal {
    Page<Role> search(String query, Pageable pageable);

    Page<Role> search(Query query);

    @Async
    void index(Role entity);

    @Async
    void deleteFromIndexById(Long id);
}

class RoleSearchRepositoryInternalImpl implements RoleSearchRepositoryInternal {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final RoleRepository repository;

    RoleSearchRepositoryInternalImpl(ElasticsearchTemplate elasticsearchTemplate, RoleRepository repository) {
        this.elasticsearchTemplate = elasticsearchTemplate;
        this.repository = repository;
    }

    @Override
    public Page<Role> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        return search(nativeQuery.setPageable(pageable));
    }

    @Override
    public Page<Role> search(Query query) {
        SearchHits<Role> searchHits = elasticsearchTemplate.search(query, Role.class);
        List<Role> hits = searchHits.map(SearchHit::getContent).stream().toList();
        return new PageImpl<>(hits, query.getPageable(), searchHits.getTotalHits());
    }

    @Override
    public void index(Role entity) {
        repository.findOneWithEagerRelationships(entity.getId()).ifPresent(elasticsearchTemplate::save);
    }

    @Override
    public void deleteFromIndexById(Long id) {
        elasticsearchTemplate.delete(String.valueOf(id), Role.class);
    }
}
