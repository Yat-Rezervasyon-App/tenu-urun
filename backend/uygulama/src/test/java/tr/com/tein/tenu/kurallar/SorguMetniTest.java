package tr.com.tein.tenu.kurallar;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SorguMetniTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '~', textBlock = """
            select * from a                                                        | a
            SELECT * FROM public."A" x                                             | public.a
            select * from a x, b as y, c                                           | a,b,c
            select * from a x join b on f(x.id, 1) = 2, c left join only d using (id) | a,b,c,d
            select * from (a join b on true)                                       | a,b
            select * from a, lateral (select 1 from b) x                           | a,b
            select * from a where id in (select id from /* from x */ b) -- from x  | a,b
            select extract(year from z), trim(both ' ' from m), (select 1 from b) from a | b,a
            select * from a where x is not distinct from y and m = ' from x'       | a
            select * from a where m = E'\\' from x' or m = $$ from x $$ or z::date = :from | a
            select * from a, unnest(:idler) i, b                                   | a,b
            select * from a order by x, y limit 1 for update of a, b skip locked   | a
            select * from a union select * from b                                  | a,b
            insert into a(x, y) select x, y from b                                 | a,b
            insert into a (x) values (1) on conflict (x) do update set x = 1, y = 2 | a
            update a set x = 1, y = 2 from b, c where true                         | a,b,c
            delete from a using b, c where true                                    | a,b,c
            merge into a using b on true when matched then update set x = 1, y = 2 | a,b
            merge into a using b on true when matched then delete                  | a,b
            with recursive x(id) as (select 1 from a), y as (select 1 from x) select * from x, y, b | a,b
            insert into a with x as (select 1 from b), y as (select 1 from x) select * from x, y | a,b
            insert into a (y) with x as (select 1 from b) select * from x          | a,b
            truncate table a, b                                                    | a,b
            lock table only a, b in share mode                                     | a,b
            select 1; truncate table a                                             | a
            lock a                                                                 | a
            call a()                                                               | a
            select x from #{#entityName} t, b where t.x = :#{#y.z}                 | b
            select x from #{#tablo}                                                | #
            from A a, B b                                                          | a,b
            delete A                                                               | a
            select x from A x where exists (from B y, C z)                         | a,b,c
            select x from A x join fetch x.liste, in(x.diger) y, B b               | a,x.liste,x.diger,b
            select x from A x join x.liste y with y.z = true, B b                  | a,x.liste,b
            """)
    void okunanVeYazilanTablolarBulunur(String metin, String beklenen) {
        assertThat(SorguMetni.tablolar(metin, Set.of())).containsExactlyInAnyOrder(beklenen.split(","));
    }

    @Test
    void geciciTabloAdiGercekTabloyuGizlemez() {
        String sql = "with a as (select * from a) select * from a";
        assertThat(SorguMetni.tablolar(sql, Set.of())).isEmpty();
        assertThat(SorguMetni.tablolar(sql, Set.of("a"))).containsExactly("a");
    }
}
