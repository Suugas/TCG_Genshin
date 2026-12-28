package fr.cordonnier.tcg.modelsBis.game_events;

/** Un fait déjà appliqué au modèle, que la vue doit montrer. */
public sealed interface GameEvent
        permits SkillUsed, Damaged, ChoiceRequired, Announced, GameOver, CardPlayed, CardsDrawn, CardsReturned, SummonActed {}
