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
package fr.paris.lutece.plugins.temporarycode.business;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

import fr.paris.lutece.portal.service.plugin.Plugin;
import fr.paris.lutece.util.ReferenceList;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

/**
 * In memory temporary code DAO: the unit tests run without a database (the SQL is proven by the e2e bench)
 */
@ApplicationScoped
@Alternative
@Priority( 1 )
public class MemoryTemporaryCodeDAO implements ITemporaryCodeDAO
{
    private final Map<Integer, TemporaryCode> _map = new TreeMap<>( );
    private final AtomicInteger _nextId = new AtomicInteger( 1 );

    @Override
    public synchronized void insert( TemporaryCode temporaryCode, Plugin plugin )
    {
        temporaryCode.setId( _nextId.getAndIncrement( ) );
        _map.put( temporaryCode.getId( ), temporaryCode );
    }

    @Override
    public synchronized void store( TemporaryCode temporaryCode, Plugin plugin )
    {
        _map.put( temporaryCode.getId( ), temporaryCode );
    }

    @Override
    public synchronized void delete( int nKey, Plugin plugin )
    {
        _map.remove( nKey );
    }

    @Override
    public synchronized Optional<TemporaryCode> load( int nKey, Plugin plugin )
    {
        return Optional.ofNullable( _map.get( nKey ) );
    }

    @Override
    public synchronized Optional<TemporaryCode> loadByUserIdAndCode( String strUserId, String strCode, String strActionName, Plugin plugin )
    {
        return _map.values( ).stream( ).filter( c -> Objects.equals( c.getUserId( ), strUserId ) && Objects.equals( c.getCode( ), strCode )
                && Objects.equals( c.getActionName( ), strActionName ) ).findFirst( );
    }

    @Override
    public synchronized Optional<TemporaryCode> loadByUserAndActionName( String strUserId, String strActionName, Plugin plugin )
    {
        return _map.values( ).stream( ).filter( c -> Objects.equals( c.getUserId( ), strUserId ) && Objects.equals( c.getActionName( ), strActionName ) )
                .findFirst( );
    }

    @Override
    public synchronized Optional<TemporaryCode> loadByCodeAndActionName( String strCode, String strActionName, Plugin plugin )
    {
        return _map.values( ).stream( ).filter( c -> Objects.equals( c.getCode( ), strCode ) && Objects.equals( c.getActionName( ), strActionName ) )
                .findFirst( );
    }

    @Override
    public synchronized List<TemporaryCode> selectTemporaryCodesList( Plugin plugin )
    {
        return new ArrayList<>( _map.values( ) );
    }

    @Override
    public synchronized List<Integer> selectIdTemporaryCodesList( Plugin plugin )
    {
        return new ArrayList<>( _map.keySet( ) );
    }

    @Override
    public synchronized ReferenceList selectTemporaryCodesReferenceList( Plugin plugin )
    {
        ReferenceList list = new ReferenceList( );
        _map.values( ).forEach( c -> list.addItem( c.getId( ), c.getCode( ) ) );
        return list;
    }

    @Override
    public synchronized List<TemporaryCode> selectTemporaryCodesListByIds( Plugin plugin, List<Integer> listIds )
    {
        return _map.values( ).stream( ).filter( c -> listIds.contains( c.getId( ) ) ).toList( );
    }
}
