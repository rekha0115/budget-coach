package com.bp.bp.model;

import jakarta.persistence.*;

@Entity
@Table(name = "merchant_mappings",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "merchant"}))
public class MerchantMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(nullable = false)
    private String merchant;
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getMerchant() { return merchant; }
    public void setMerchant(String merchant) { this.merchant = merchant; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}