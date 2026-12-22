package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {

    @Query("""
            select distinct o from TutoringOffer o
            join o.topicTags t
            where lower(t) = lower(:tag)
            order by o.id
            """)
    List<TutoringOffer> findDistinctByTag(@Param("tag") String tag);

    @Query("select o from TutoringOffer o where o.owner.id = :ownerId order by o.id")
    List<TutoringOffer> findByOwner_Id(@Param("ownerId") Long ownerId);
}
