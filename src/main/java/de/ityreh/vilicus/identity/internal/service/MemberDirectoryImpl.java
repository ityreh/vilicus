package de.ityreh.vilicus.identity.internal.service;

import de.ityreh.vilicus.identity.api.MemberDirectory;
import de.ityreh.vilicus.identity.api.MemberId;
import de.ityreh.vilicus.identity.internal.repository.MemberRepository;
import org.springframework.stereotype.Service;

@Service
public class MemberDirectoryImpl implements MemberDirectory {

    private final MemberRepository members;

    public MemberDirectoryImpl(MemberRepository members) {
        this.members = members;
    }

    @Override
    public boolean exists(MemberId memberId) {
        return members.existsById(memberId.value());
    }
}
