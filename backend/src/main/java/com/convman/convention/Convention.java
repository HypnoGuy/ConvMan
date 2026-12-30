package com.convman.convention;

import com.convman.common.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import org.hibernate.proxy.HibernateProxy;

@Entity
@Table(
        name = "conventions",
        uniqueConstraints = @UniqueConstraint(name = "uq_conventions_code", columnNames = "code"),
        indexes = @Index(name = "idx_conventions_start_date", columnList = "start_date"))
class Convention extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, length = 6)
    private String code;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "tickets_on_sale_date")
    private LocalDate ticketsOnSaleDate;

    @Column(name = "tickets_off_sale_date")
    private LocalDate ticketsOffSaleDate;

    protected Convention() {
    }

    Convention(
            String code,
            LocalDate startDate,
            LocalDate endDate,
            LocalDate ticketsOnSaleDate,
            LocalDate ticketsOffSaleDate
    ) {
        this.code = normalizeCode(code);
        this.startDate = startDate;
        this.endDate = endDate;
        this.ticketsOnSaleDate = ticketsOnSaleDate;
        this.ticketsOffSaleDate = ticketsOffSaleDate;
    }

    static String normalizeCode(String code) {
        return code == null ? null : code.trim().toUpperCase(Locale.ROOT);
    }

    @PrePersist
    @PreUpdate
    private void normalizeFields() {
        this.code = normalizeCode(this.code);
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = normalizeCode(code);
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getTicketsOnSaleDate() {
        return ticketsOnSaleDate;
    }

    public void setTicketsOnSaleDate(LocalDate ticketsOnSaleDate) {
        this.ticketsOnSaleDate = ticketsOnSaleDate;
    }

    public LocalDate getTicketsOffSaleDate() {
        return ticketsOffSaleDate;
    }

    public void setTicketsOffSaleDate(LocalDate ticketsOffSaleDate) {
        this.ticketsOffSaleDate = ticketsOffSaleDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        Class<?> oEffectiveClass = o instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass()
                : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass()
                : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) {
            return false;
        }
        Convention that = (Convention) o;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return this instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Convention[id=" + id
                + ", code=" + code
                + ", startDate=" + startDate
                + ", endDate=" + endDate
                + ", version=" + getVersion()
                + "]";
    }
}
