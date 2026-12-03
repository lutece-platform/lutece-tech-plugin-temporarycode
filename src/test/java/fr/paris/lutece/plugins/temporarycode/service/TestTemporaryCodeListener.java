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

import java.util.ArrayList;
import java.util.List;

import fr.paris.lutece.plugins.temporarycode.business.TemporaryCode;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Listener registered as a CDI bean in the tests: records the notifications of the temporary code service
 */
@ApplicationScoped
public class TestTemporaryCodeListener implements ICreateTemporaryCodeListener, IRemoveTemporaryCodeListener
{
    private final List<TemporaryCode> _listCreated = new ArrayList<>( );
    private final List<TemporaryCode> _listRemoved = new ArrayList<>( );
    private final List<Boolean> _listExpired = new ArrayList<>( );

    @Override
    public void onCreate( TemporaryCode temporaryCode )
    {
        _listCreated.add( temporaryCode );
    }

    @Override
    public void onRemove( TemporaryCode temporaryCode, boolean bExpiredTemporaryCode )
    {
        _listRemoved.add( temporaryCode );
        _listExpired.add( bExpiredTemporaryCode );
    }

    /**
     * Forget the recorded notifications
     */
    public void clear( )
    {
        _listCreated.clear( );
        _listRemoved.clear( );
        _listExpired.clear( );
    }

    /**
     * @return the codes notified as created
     */
    public List<TemporaryCode> getCreated( )
    {
        return _listCreated;
    }

    /**
     * @return the codes notified as removed
     */
    public List<TemporaryCode> getRemoved( )
    {
        return _listRemoved;
    }

    /**
     * @return for each removal, whether the code was expired
     */
    public List<Boolean> getExpired( )
    {
        return _listExpired;
    }
}
