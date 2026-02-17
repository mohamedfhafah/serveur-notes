package fr.univ_amu.fr.formation.m1info.gla.storage.xml;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseFormulaDTO;

public class FormulaCourseDTOXMLConvertor {
    String toXML(CourseFormulaDTO courseFormulaDTO){
        XmlMapper xmlMapper = new XmlMapper();
        try {
            return xmlMapper.writeValueAsString(courseFormulaDTO);
        }
        catch (JsonProcessingException e) {
            throw new IllegalStateException("Error converting FormulaCourseDTO to XML", e);
        }
    }

    CourseFormulaDTO fromXML(String xml){
        XmlMapper xmlMapper = new XmlMapper();
        try {
            return xmlMapper.readValue(xml, CourseFormulaDTO.class);
        }
        catch (JsonProcessingException e) {
            throw new IllegalStateException("Error converting XML to FormulaCourseDTO", e);
        }
    }
}
