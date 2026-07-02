package com.mycompany.myapp.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class AlertStatusCriteriaTest {

    @Test
    void newAlertStatusCriteriaHasAllFiltersNullTest() {
        var alertStatusCriteria = new AlertStatusCriteria();
        assertThat(alertStatusCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void alertStatusCriteriaFluentMethodsCreatesFiltersTest() {
        var alertStatusCriteria = new AlertStatusCriteria();

        setAllFilters(alertStatusCriteria);

        assertThat(alertStatusCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void alertStatusCriteriaCopyCreatesNullFilterTest() {
        var alertStatusCriteria = new AlertStatusCriteria();
        var copy = alertStatusCriteria.copy();

        assertThat(alertStatusCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(alertStatusCriteria)
        );
    }

    @Test
    void alertStatusCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var alertStatusCriteria = new AlertStatusCriteria();
        setAllFilters(alertStatusCriteria);

        var copy = alertStatusCriteria.copy();

        assertThat(alertStatusCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(alertStatusCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var alertStatusCriteria = new AlertStatusCriteria();

        assertThat(alertStatusCriteria).hasToString("AlertStatusCriteria{}");
    }

    private static void setAllFilters(AlertStatusCriteria alertStatusCriteria) {
        alertStatusCriteria.id();
        alertStatusCriteria.code();
        alertStatusCriteria.name();
        alertStatusCriteria.distinct();
    }

    private static Condition<AlertStatusCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getCode()) &&
                condition.apply(criteria.getName()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<AlertStatusCriteria> copyFiltersAre(AlertStatusCriteria copy, BiFunction<Object, Object, Boolean> condition) {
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
