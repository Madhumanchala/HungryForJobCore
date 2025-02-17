package com.comunus.hungryForJobCore.security.jwt;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.comunus.hungryForJobCore.security.services.UserDetailsImpl;
import com.comunus.hungryForJobCore.security.services.UserDetailsServiceImpl;

//import com.comunus.hungryForJobsCore.controller.LoginController;
//import com.comunus.hungryForJobsCore.security.services.UserDetailsImpl;
//import com.comunus.hungryForJobsCore.security.services.UserDetailsServiceImpl;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;


@Log4j2
public class AuthTokenFilter extends OncePerRequestFilter {
  @Autowired
  private JwtTokenUtil jwtTokenUtil;

  @Autowired
  private UserDetailsServiceImpl userDetailsService;
  
  @Autowired
  HttpSession session;
  

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    try {
      String jwt = parseJwt(request);
      log.info("request path:"+request.getRequestURL());
      if(jwt==null) {
    	  logger.error("@@@@ Token not found @@@@");
      }
      if (jwt != null && jwtTokenUtil.validateJwtToken(jwt)) {
    	UserDetailsImpl userDetailsImpl = jwtTokenUtil.getUserDetailsImplFromJWT(jwt);
        logger.info("@@@@ username :"+userDetailsImpl.getUsername());
        session.setAttribute("updatevalue","0");
        UserDetails userDetails = userDetailsService.loadUserByUsername(userDetailsImpl.getUsername());
        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        //generate fresh token
        String token = jwtTokenUtil.generateJwtToken(authentication);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        response.setHeader("auth", token);
      }
    } catch (Exception e) {
    	e.printStackTrace();
      logger.error("Cannot set user authentication: {}", e);
    }
    filterChain.doFilter(request, response);
  }

  private String parseJwt(HttpServletRequest request) {
	log.info("Header names:"+request.getHeaderNames());  
    String headerAuth = request.getHeader("Authorization");
     session.setAttribute("roletype", request.getHeader("roletype")!=null?request.getHeader("roletype").toString():null);
    if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
      return headerAuth.substring(7);
    }

    return null;
  }
  
}
