package com.example.repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import com.example.model.Product;

@Repository
public class JdbcProductRepository implements ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Product> ROW_MAPPER = new RowMapper<Product>() {
        @Override
        public Product mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Product(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getBigDecimal("price"));
        }
    };

    public JdbcProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Product> findAll() {
        return jdbcTemplate.query("SELECT id, name, price FROM product ORDER BY id", ROW_MAPPER);
    }

    @Override
    public Optional<Product> findById(long id) {
        List<Product> list =
                jdbcTemplate.query("SELECT id, name, price FROM product WHERE id = ?", ROW_MAPPER, id);
        return list.stream().findFirst();
    }

    @Override
    public void save(Product product) {
        if (product.getId() == null) {
            insert(product);
        } else {
            jdbcTemplate.update(
                    "UPDATE product SET name = ?, price = ? WHERE id = ?",
                    product.getName(),
                    product.getPrice(),
                    product.getId());
        }
    }

    private void insert(Product product) {
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(
                connection -> {
                    var ps = connection.prepareStatement(
                            "INSERT INTO product (name, price) VALUES (?, ?)", new String[] {"id"});
                    ps.setString(1, product.getName());
                    ps.setBigDecimal(2, product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO);
                    return ps;
                },
                keyHolder);
        Number key = keyHolder.getKey();
        if (key != null) {
            product.setId(key.longValue());
        }
    }

    @Override
    public void deleteById(long id) {
        jdbcTemplate.update("DELETE FROM product WHERE id = ?", id);
    }
}
