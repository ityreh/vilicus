package de.ityreh.vilicus.identity.internal.security;

import de.ityreh.vilicus.identity.internal.repository.MemberRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MemberDetailsService implements UserDetailsService {

    private final MemberRepository members;

    public MemberDetailsService(MemberRepository members) {
        this.members = members;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return members.findByEmailIgnoreCase(email)
                .map(MemberDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("No member with email " + email));
    }
}
