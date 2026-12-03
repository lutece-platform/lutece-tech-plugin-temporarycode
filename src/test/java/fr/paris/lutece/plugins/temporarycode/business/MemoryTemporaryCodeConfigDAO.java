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
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;

import fr.paris.lutece.portal.service.plugin.Plugin;
import fr.paris.lutece.util.ReferenceList;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;

/**
 * In memory temporary code configuration DAO: the unit tests run without a database (the SQL is proven by the e2e bench)
 */
@ApplicationScoped
@Alternative
@Priority( 1 )
public class MemoryTemporaryCodeConfigDAO implements ITemporaryCodeConfigDAO
{
    private final Map<Integer, TemporaryCodeConfig> _map = new TreeMap<>( );
    private final AtomicInteger _nextId = new AtomicInteger( 1 );

    @Override
    public synchronized void insert( TemporaryCodeConfig config, Plugin plugin )
    {
        config.setId( _nextId.getAndIncrement( ) );
        _map.put( config.getId( ), copy( config ) );
    }

    @Override
    public synchronized void store( TemporaryCodeConfig config, Plugin plugin )
    {
        _map.put( config.getId( ), copy( config ) );
    }

    @Override
    public synchronized void delete( int nKey, Plugin plugin )
    {
        _map.remove( nKey );
    }

    @Override
    public synchronized void clearDefaultFlag( Plugin plugin )
    {
        _map.values( ).forEach( c -> c.setDefault( false ) );
    }

    @Override
    public synchronized Optional<TemporaryCodeConfig> load( int nKey, Plugin plugin )
    {
        return Optional.ofNullable( _map.get( nKey ) ).map( MemoryTemporaryCodeConfigDAO::copy );
    }

    @Override
    public synchronized Optional<TemporaryCodeConfig> loadDefaultConfig( Plugin plugin )
    {
        return _map.values( ).stream( ).filter( TemporaryCodeConfig::isDefault ).findFirst( ).map( MemoryTemporaryCodeConfigDAO::copy );
    }

    @Override
    public synchronized List<TemporaryCodeConfig> selectTemporaryCodeConfigsList( Plugin plugin )
    {
        return _map.values( ).stream( ).map( MemoryTemporaryCodeConfigDAO::copy ).toList( );
    }

    @Override
    public synchronized List<Integer> selectIdTemporaryCodeConfigsList( Plugin plugin )
    {
        return new ArrayList<>( _map.keySet( ) );
    }

    @Override
    public synchronized ReferenceList selectTemporaryCodeConfigsReferenceList( Plugin plugin )
    {
        ReferenceList list = new ReferenceList( );
        _map.values( ).forEach( c -> list.addItem( c.getId( ), c.getCharacterType( ) ) );
        return list;
    }

    @Override
    public synchronized List<TemporaryCodeConfig> selectTemporaryCodeConfigsListByIds( Plugin plugin, List<Integer> listIds )
    {
        return _map.values( ).stream( ).filter( c -> listIds.contains( c.getId( ) ) ).map( MemoryTemporaryCodeConfigDAO::copy ).toList( );
    }

    private static TemporaryCodeConfig copy( TemporaryCodeConfig config )
    {
        TemporaryCodeConfig copy = new TemporaryCodeConfig( );
        copy.setId( config.getId( ) );
        copy.setCodeLength( config.getCodeLength( ) );
        copy.setValidityTime( config.getValidityTime( ) );
        copy.setCharacterType( config.getCharacterType( ) );
        copy.setDefault( config.isDefault( ) );
        return copy;
    }
}
