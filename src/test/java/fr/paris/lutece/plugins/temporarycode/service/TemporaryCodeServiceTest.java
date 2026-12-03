/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *"
 * License 1.0
 */
package fr.paris.lutece.plugins.temporarycode.service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.temporarycode.business.EnumCharacterType;
import fr.paris.lutece.plugins.temporarycode.business.TemporaryCode;
import fr.paris.lutece.plugins.temporarycode.business.TemporaryCodeConfig;
import fr.paris.lutece.plugins.temporarycode.business.TemporaryCodeConfigHome;
import fr.paris.lutece.plugins.temporarycode.business.TemporaryCodeHome;
import fr.paris.lutece.test.LuteceTestCase;
import jakarta.inject.Inject;

/**
 * Tests of the temporary code service: generation, validation, use, CDI listeners and the expired codes daemon
 */
public class TemporaryCodeServiceTest extends LuteceTestCase
{
    private static final String USER_ID = "TemporaryCodeServiceTest-user";
    private static final String ACTION_NAME = "TemporaryCodeServiceTest-action";
    private static final String COMPLEMENTARY_INFO = "complementary@info.test";
    private static final int CODE_LENGTH = 6;

    @Inject
    private TemporaryCodeService _service;

    @Inject
    private TestTemporaryCodeListener _listener;

    private TemporaryCodeConfig _config;

    @BeforeEach
    @Override
    protected void setUp( ) throws Exception
    {
        super.setUp( );
        _config = new TemporaryCodeConfig( );
        _config.setCodeLength( CODE_LENGTH );
        _config.setValidityTime( 10 );
        _config.setCharacterType( EnumCharacterType.NUMERIC.name( ) );
        TemporaryCodeConfigHome.create( _config );
        _listener.clear( );
    }

    @AfterEach
    @Override
    protected void tearDown( ) throws Exception
    {
        TemporaryCodeHome.findByUserIdAndActionName( USER_ID, ACTION_NAME ).ifPresent( c -> TemporaryCodeHome.remove( c.getId( ) ) );
        TemporaryCodeConfigHome.remove( _config.getId( ) );
        super.tearDown( );
    }

    @Test
    public void testGenerateValidateAndUse( )
    {
        TemporaryCode code = _service.generateTemporaryCode( _config.getId( ), USER_ID, ACTION_NAME, COMPLEMENTARY_INFO );

        assertNotNull( code );
        assertEquals( CODE_LENGTH, code.getCode( ).length( ) );
        assertTrue( code.getCode( ).chars( ).allMatch( Character::isDigit ), "a NUMERIC configuration gives digits only" );
        assertEquals( 1, _listener.getCreated( ).size( ), "the creation listeners are CDI beans and are notified" );

        assertTrue( _service.isValidTemporaryCode( USER_ID, code.getCode( ), ACTION_NAME ) );
        assertFalse( _service.isValidTemporaryCode( USER_ID, code.getCode( ), "another-action" ) );
        assertEquals( COMPLEMENTARY_INFO, _service.getComplementaryInfo( USER_ID, code.getCode( ), ACTION_NAME ) );
        assertEquals( code.getId( ), _service.getTemporaryCode( code.getCode( ), ACTION_NAME ).getId( ) );

        _service.useTemporaryCode( USER_ID, code.getCode( ), ACTION_NAME );

        assertFalse( _service.isValidTemporaryCode( USER_ID, code.getCode( ), ACTION_NAME ), "a used code is removed" );
        assertEquals( 1, _listener.getRemoved( ).size( ), "the removal listeners are CDI beans and are notified" );
        assertFalse( _listener.getExpired( ).get( 0 ), "a used code is not an expired one" );
    }

    @Test
    public void testNewCodeReplacesThePreviousOne( )
    {
        TemporaryCode first = _service.generateTemporaryCode( _config.getId( ), USER_ID, ACTION_NAME );
        TemporaryCode second = _service.generateTemporaryCode( _config.getId( ), USER_ID, ACTION_NAME );

        assertTrue( TemporaryCodeHome.findByPrimaryKey( first.getId( ) ).isEmpty( ), "the previous code of the same user and action is removed" );
        assertTrue( TemporaryCodeHome.findByPrimaryKey( second.getId( ) ).isPresent( ) );
    }

    @Test
    public void testUnknownConfiguration( )
    {
        assertNull( _service.generateTemporaryCode( -1, USER_ID, ACTION_NAME ) );
        assertTrue( _listener.getCreated( ).isEmpty( ) );
    }

    @Test
    @SuppressWarnings( "removal" )
    public void testDeprecatedGetInstanceReturnsTheCdiBean( )
    {
        TemporaryCode code = TemporaryCodeService.getInstance( ).generateTemporaryCode( _config.getId( ), USER_ID, ACTION_NAME );

        assertNotNull( code );
        assertEquals( 1, _listener.getCreated( ).size( ), "getInstance( ) keeps notifying the CDI listeners" );
    }

    @Test
    public void testDaemonRemovesExpiredCodes( )
    {
        TemporaryCode code = _service.generateTemporaryCode( _config.getId( ), USER_ID, ACTION_NAME );
        code.setValidityDate( Timestamp.from( Instant.now( ).minusSeconds( 60 ) ) );
        TemporaryCodeHome.update( code );
        _listener.clear( );

        new ClearExpiredTemporaryCodeDaemon( ).run( );

        Optional<TemporaryCode> stored = TemporaryCodeHome.findByPrimaryKey( code.getId( ) );
        assertTrue( stored.isEmpty( ), "the expired code is removed" );
        assertEquals( 1, _listener.getRemoved( ).size( ) );
        assertTrue( _listener.getExpired( ).get( 0 ), "the daemon notifies an expired removal" );
    }
}
