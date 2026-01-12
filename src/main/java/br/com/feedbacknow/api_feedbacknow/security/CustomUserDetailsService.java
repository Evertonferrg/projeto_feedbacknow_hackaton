package br.com.feedbacknow.api_feedbacknow.security;


import br.com.feedbacknow.api_feedbacknow.domain.User; // Sua entidade
import br.com.feedbacknow.api_feedbacknow.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 1. Busca o usuário direto no seu banco
        User user = userRepository.findByUsername(username);

        // 2. Se não existir, lança erro
        if (user == null) {
            throw new UsernameNotFoundException("Usuário não encontrado: " + username);
        }

        // 3. RETORNE O SEU USER DIRETAMENTE
        // O Spring Security aceita isso porque sua classe User implementa UserDetails
        return user;
    }
}
