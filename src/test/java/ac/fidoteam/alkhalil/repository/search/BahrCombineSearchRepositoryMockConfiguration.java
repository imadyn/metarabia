package ac.fidoteam.alkhalil.repository.search;

import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Configuration;

/**
 * Configure Mock versions of {@link BahrCombineSearchRepository} and {@link BahrCombineBisSearchRepository}
 * to test the application without starting Elasticsearch.
 */
@Configuration
public class BahrCombineSearchRepositoryMockConfiguration {

    @MockBean
    private BahrCombineSearchRepository mockBahrCombineSearchRepository;

    @MockBean
    private BahrCombineBisSearchRepository mockBahrCombineBisSearchRepository;

}
