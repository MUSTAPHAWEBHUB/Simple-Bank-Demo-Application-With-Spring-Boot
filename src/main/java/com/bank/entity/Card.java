package com.bank.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "cards")
public class Card {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "cardid", nullable = false, updatable = false)
	private UUID cardid;

	@Column(nullable = false, unique = true)
	private String cardNumber;

	@Column(nullable = false)
	private String cardHolder;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal balance;

	private LocalDate iss;

	private LocalDate exp;

	@Column(nullable = false)
	private String cvv;

	@Column(nullable = false)
	private String pin;

	private String billingAddress;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "owner_id", nullable = false)
	private User owner;

	@OneToMany(mappedBy = "card", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Transaction> transactions;
    

	@Default
	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "card_roles", joinColumns = @JoinColumn(name = "card_id"))
	@Column(name = "role", nullable = false)
	private List<String> roles = new ArrayList<>();
}
