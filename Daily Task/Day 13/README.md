# Day 13 – Functional Programming

## Objective
Learn Java functional programming concepts and apply them through a Product Filter Engine.

## Concepts Covered
- Lambda expressions
- Functional interfaces: Predicate, Function, Consumer, Supplier
- Predicate composition: `and()`, `or()`, `negate()`
- Function composition: `andThen()`, `compose()`
- Method references
- Effectively final variable capture
- Custom functional interfaces

## Implementation
Created a Product Filter Engine using:
- Predicate-based product filtering
- Function chains for transforming product data
- Consumer for displaying results
- Supplier for default product creation
- Custom `ProductRule` functional interface
- All four types of method references

## Project Integration
Reviewed the Farmers' Crop Marketplace application. Existing lambda expressions and method references were retained. No suitable anonymous inner classes required conversion.

## Technologies
- Java
- Java Streams API
- Functional Interfaces