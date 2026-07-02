package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AnalysisStatusCriteriaTest {

    @Test
    void newAnalysisStatusCriteriaHasAllFiltersNullTest() {
        var analysisStatusCriteria = new AnalysisStatusCriteria();
        assertThat(analysisStatusCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void analysisStatusCriteriaFluentMethodsCreatesFiltersTest() {
        var analysisStatusCriteria = new AnalysisStatusCriteria();

        setAllFilters(analysisStatusCriteria);

        assertThat(analysisStatusCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void analysisStatusCriteriaCopyCreatesNullFilterTest() {
        var analysisStatusCriteria = new AnalysisStatusCriteria();
        var copy = analysisStatusCriteria.copy();

        assertThat(analysisStatusCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(analysisStatusCriteria)
        );
    }

    @Test
    void analysisStatusCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var analysisStatusCriteria = new AnalysisStatusCriteria();
        setAllFilters(analysisStatusCriteria);

        var copy = analysisStatusCriteria.copy();

        assertThat(analysisStatusCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(analysisStatusCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var analysisStatusCriteria = new AnalysisStatusCriteria();

        assertThat(analysisStatusCriteria).hasToString("AnalysisStatusCriteria{}");
    }

    private static void setAllFilters(AnalysisStatusCriteria analysisStatusCriteria) {
        analysisStatusCriteria.id();
        analysisStatusCriteria.code();
        analysisStatusCriteria.name();
        analysisStatusCriteria.distinct();
    }

    private static Condition<AnalysisStatusCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCode()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AnalysisStatusCriteria> copyFiltersAre(
        AnalysisStatusCriteria copy,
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
