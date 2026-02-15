package com.luxury.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.WebAttributes;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.luxury.model.UserDtls;
import com.luxury.repository.UserRepository;
import com.luxury.service.UserService;
import com.luxury.util.AppConstant;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthFailureHandlerImpl extends SimpleUrlAuthenticationFailureHandler {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserService userService;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException, ServletException {

		String email = request.getParameter("username");
		UserDtls user = userRepository.findByEmail(email);
		if (user != null) {

			if (user.getIsEnabled()) {
				if (user.getAccounNonLocked()) {
					// how much attept to be lock
					if (user.getFailedAttempt() < AppConstant.ATTEMPT_TIME) {
						userService.increaseFailedAttept(user);
					} else {
						userService.userAccountLock(user);
						exception = new LockedException("your account is Locked !! failed Attempt 3");
					}

				} else {
					// after complete 1 hr still the your account is Locked show to handle it check
					// expired
					if (userService.unlockAccountTimeExpired(user)) {
						exception = new LockedException("your account is UnLock !! please try to login");
					} else {
						exception = new LockedException("your account is Locked !! please try after sometime");
					}
				}
			} else {
				exception = new LockedException("your account is inactive");
			}
		} else {
			exception = new LockedException("Email and password inactive");
		}
		super.setDefaultFailureUrl("/signin?error");
		super.onAuthenticationFailure(request, response, exception);
		// alternate way using webAttributes
//		request.getSession().setAttribute(WebAttributes.AUTHENTICATION_EXCEPTION, exception); 
//	    response.sendRedirect("/signin?error=true"); 
	}

}
