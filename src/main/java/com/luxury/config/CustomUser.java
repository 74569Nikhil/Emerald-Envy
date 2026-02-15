package com.luxury.config;

import java.util.Arrays;
import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.luxury.model.UserDtls;

public class CustomUser implements UserDetails {

	private UserDtls userDtls;

	public CustomUser(UserDtls userDtls) {
		super();
		this.userDtls = userDtls;
	}

	
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		//use to give the role of user
		SimpleGrantedAuthority authority = new SimpleGrantedAuthority(userDtls.getRole());
		//convert to list
		return Arrays.asList(authority);
	}

	@Override
	public String getPassword() {
		return userDtls.getPassword();
	}

	@Override
	public String getUsername() {
		return userDtls.getEmail();
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return userDtls.getAccounNonLocked();
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return userDtls.getIsEnabled();
	}
}
