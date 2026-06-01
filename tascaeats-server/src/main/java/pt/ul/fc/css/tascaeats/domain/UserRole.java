package pt.ul.fc.css.tascaeats.domain;

/**
 * Perfis de utilizador no sistema TascaEats.
 *
 * <p>"Um utilizador pode interagir com o sistema com diferentes perfis: como Cliente, como
 * Administrador do Restaurante ou como Entregador."
 *
 * <p>Por simplificação, um utilizador não pode ter múltiplos papéis simultaneamente.
 */
public enum UserRole {
  CUSTOMER,
  RESTAURANT_ADMIN,
  COURIER
}
