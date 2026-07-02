package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class DataSourceTypeCriteriaTest {

    @Test
    void newDataSourceTypeCriteriaHasAllFiltersNullTest() {
        var dataSourceTypeCriteria = new DataSourceTypeCriteria();
        assertThat(dataSourceTypeCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void dataSourceTypeCriteriaFluentMethodsCreatesFiltersTest() {
        var dataSourceTypeCriteria = new DataSourceTypeCriteria();

        setAllFilters(dataSourceTypeCriteria);

        assertThat(dataSourceTypeCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void dataSourceTypeCriteriaCopyCreatesNullFilterTest() {
        var dataSourceTypeCriteria = new DataSourceTypeCriteria();
        var copy = dataSourceTypeCriteria.copy();

        assertThat(dataSourceTypeCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(dataSourceTypeCriteria)
        );
    }

    @Test
    void dataSourceTypeCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var dataSourceTypeCriteria = new DataSourceTypeCriteria();
        setAllFilters(dataSourceTypeCriteria);

        var copy = dataSourceTypeCriteria.copy();

        assertThat(dataSourceTypeCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(dataSourceTypeCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var dataSourceTypeCriteria = new DataSourceTypeCriteria();

        assertThat(dataSourceTypeCriteria).hasToString("DataSourceTypeCriteria{}");
    }

    private static void setAllFilters(DataSourceTypeCriteria dataSourceTypeCriteria) {
        dataSourceTypeCriteria.id();
        dataSourceTypeCriteria.code();
        dataSourceTypeCriteria.name();
        dataSourceTypeCriteria.distinct();
    }

    private static Condition<DataSourceTypeCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCode()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<DataSourceTypeCriteria> copyFiltersAre(
        DataSourceTypeCriteria copy,
        BiFunction<Object, Object, Boolean> condition
    ) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getCode(), copy.getCode()) &&
                condition.apply(criteria.getName(), copy.getName()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
