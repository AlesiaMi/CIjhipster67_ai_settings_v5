package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class RunStatusCriteriaTest {

    @Test
    void newRunStatusCriteriaHasAllFiltersNullTest() {
        var runStatusCriteria = new RunStatusCriteria();
        assertThat(runStatusCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void runStatusCriteriaFluentMethodsCreatesFiltersTest() {
        var runStatusCriteria = new RunStatusCriteria();

        setAllFilters(runStatusCriteria);

        assertThat(runStatusCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void runStatusCriteriaCopyCreatesNullFilterTest() {
        var runStatusCriteria = new RunStatusCriteria();
        var copy = runStatusCriteria.copy();

        assertThat(runStatusCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(runStatusCriteria)
        );
    }

    @Test
    void runStatusCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var runStatusCriteria = new RunStatusCriteria();
        setAllFilters(runStatusCriteria);

        var copy = runStatusCriteria.copy();

        assertThat(runStatusCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(runStatusCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var runStatusCriteria = new RunStatusCriteria();

        assertThat(runStatusCriteria).hasToString("RunStatusCriteria{}");
    }

    private static void setAllFilters(RunStatusCriteria runStatusCriteria) {
        runStatusCriteria.id();
        runStatusCriteria.code();
        runStatusCriteria.name();
        runStatusCriteria.distinct();
    }

    private static Condition<RunStatusCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCode()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<RunStatusCriteria> copyFiltersAre(RunStatusCriteria copy, BiFunction<Object, Object, Boolean> condition) {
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
