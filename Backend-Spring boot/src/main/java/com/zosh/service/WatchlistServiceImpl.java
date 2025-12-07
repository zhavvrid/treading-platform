package com.zosh.service;

import com.zosh.model.Coin;
import com.zosh.model.User;
import com.zosh.model.Watchlist;
import com.zosh.repository.WatchlistRepository;
import com.zosh.repository.CoinRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class WatchlistServiceImpl implements WatchlistService{
    @Autowired
    private WatchlistRepository watchlistRepository;
    @Autowired
    private CoinRepository coinRepository;

    @Override
    public Watchlist findUserWatchlist(Long userId) throws Exception {
        Watchlist watchlist=watchlistRepository.findByUserId(userId);
        if(watchlist==null){
            throw new Exception("watch not found");
        }
        return watchlist;
    }

    @Override
    public Watchlist createWatchList(User user) {
        Watchlist watchlist=new Watchlist();
        watchlist.setUser(user);
        return watchlistRepository.save(watchlist);
    }

    @Override
    public Watchlist findById(Long id) throws Exception {
        Optional<Watchlist> optionalWatchlist = watchlistRepository.findById(id);
        if(optionalWatchlist.isEmpty()){
            throw new Exception("watch list not found");
        }
        return optionalWatchlist.get();
    }

    @Override
    public Coin addItemToWatchlist(Coin coin, User user) throws Exception {
        // Сохраняем монету, если её ещё нет
        Coin savedCoin = coinRepository.findById(coin.getId())
                .orElseGet(() -> coinRepository.save(coin));

        Watchlist watchlist = findUserWatchlist(user.getId());

        if (watchlist.getCoins().contains(savedCoin)) {
            watchlist.getCoins().remove(savedCoin);
        } else {
            watchlist.getCoins().add(savedCoin);
        }

        watchlistRepository.save(watchlist);
        return savedCoin;
    }
}
